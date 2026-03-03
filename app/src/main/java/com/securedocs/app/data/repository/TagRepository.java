package com.securedocs.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.securedocs.app.data.local.SecureDocsDatabase;
import com.securedocs.app.data.local.TagDAO;
import com.securedocs.app.data.model.TagEntity;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import timber.log.Timber;

/**
 * TagRepository - Single source of truth for tag data
 *
 * Features:
 * - Tag CRUD operations
 * - Document count management
 * - Search and filtering
 * - Cleanup of unused tags
 *
 * @author SecureDocs Team
 */
public class TagRepository {

    private static volatile TagRepository INSTANCE;

    private final Context context;
    private final TagDAO tagDAO;
    private final Executor backgroundExecutor;

    /**
     * Private constructor for singleton pattern
     */
    private TagRepository(Context context) {
        this.context = context.getApplicationContext();

        SecureDocsDatabase database = SecureDocsDatabase.getInstance(context);
        this.tagDAO = database.tagDAO();
        this.backgroundExecutor = Executors.newFixedThreadPool(2);
    }

    /**
     * Get repository instance (singleton)
     */
    public static TagRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (TagRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new TagRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Insert a new tag (async)
     */
    public void insertTag(TagEntity tag, InsertCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                long id = tagDAO.insertTag(tag);
                Timber.d("Tag inserted with ID: %d", id);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to insert tag");
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Update tag
     */
    public void updateTag(TagEntity tag) {
        backgroundExecutor.execute(() -> {
            try {
                tag.markUpdated();
                tagDAO.updateTag(tag);
                Timber.d("Tag updated: %s", tag.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to update tag");
            }
        });
    }

    /**
     * Delete tag
     */
    public void deleteTag(TagEntity tag) {
        backgroundExecutor.execute(() -> {
            try {
                tagDAO.deleteTag(tag);
                Timber.d("Tag deleted: %s", tag.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to delete tag");
            }
        });
    }

    /**
     * Get all tags
     */
    public LiveData<List<TagEntity>> getAllTags() {
        return tagDAO.getAllTags();
    }

    /**
     * Get tag by ID
     */
    public LiveData<TagEntity> getTagById(long id) {
        return tagDAO.getTagById(id);
    }

    /**
     * Get popular tags
     */
    public LiveData<List<TagEntity>> getPopularTags(int limit) {
        return tagDAO.getPopularTags(limit);
    }

    /**
     * Get tags sorted by usage
     */
    public LiveData<List<TagEntity>> getTagsSortedByUsage() {
        return tagDAO.getTagsSortedByUsage();
    }

    /**
     * Search tags by name
     */
    public LiveData<List<TagEntity>> searchByName(String query) {
        return tagDAO.searchByName(query);
    }

    /**
     * Get unused tags
     */
    public LiveData<List<TagEntity>> getUnusedTags() {
        return tagDAO.getUnusedTags();
    }

    /**
     * Get tag count
     */
    public LiveData<Integer> getTagCount() {
        return tagDAO.getTagCount();
    }

    /**
     * Get tags for document
     */
    public LiveData<List<TagEntity>> getTagsForDocument(long documentId) {
        return tagDAO.getTagsForDocument(documentId);
    }

    /**
     * Get tags for document (synchronous)
     */
    public void getTagsForDocumentAsync(long documentId, TagListCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                List<TagEntity> tags = tagDAO.getTagsForDocumentSync(documentId);
                if (callback != null) {
                    callback.onSuccess(tags);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to get tags for document");
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Increment tag document count
     */
    public void incrementDocumentCount(long tagId) {
        backgroundExecutor.execute(() -> {
            try {
                tagDAO.incrementDocumentCount(tagId, System.currentTimeMillis());
            } catch (Exception e) {
                Timber.e(e, "Failed to increment tag document count");
            }
        });
    }

    /**
     * Decrement tag document count
     */
    public void decrementDocumentCount(long tagId) {
        backgroundExecutor.execute(() -> {
            try {
                tagDAO.decrementDocumentCount(tagId, System.currentTimeMillis());
            } catch (Exception e) {
                Timber.e(e, "Failed to decrement tag document count");
            }
        });
    }

    /**
     * Delete unused tags (cleanup)
     */
    public void deleteUnusedTags() {
        backgroundExecutor.execute(() -> {
            try {
                int deletedCount = tagDAO.deleteUnusedTags();
                Timber.d("Deleted %d unused tags", deletedCount);
            } catch (Exception e) {
                Timber.e(e, "Failed to delete unused tags");
            }
        });
    }

    /**
     * Callback interface for insert operations
     */
    public interface InsertCallback {
        void onSuccess(long tagId);
        void onError(Exception e);
    }

    /**
     * Callback interface for tag list retrieval
     */
    public interface TagListCallback {
        void onSuccess(List<TagEntity> tags);
        void onError(Exception e);
    }
}

