package com.securedocs.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.securedocs.app.data.local.DocumentDAO;
import com.securedocs.app.data.local.DocumentTagCrossRefDAO;
import com.securedocs.app.data.local.SecureDocsDatabase;
import com.securedocs.app.data.local.TagDAO;
import com.securedocs.app.data.model.DocumentEntity;
import com.securedocs.app.data.model.DocumentWithCategory;
import com.securedocs.app.data.model.DocumentWithTags;
import com.securedocs.app.data.model.TagEntity;
import com.securedocs.app.utils.FileSecurityManager;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import timber.log.Timber;

/**
 * DocumentRepository - Single source of truth for document data
 *
 * Features:
 * - MVVM repository pattern
 * - Background thread handling
 * - Encryption integration
 * - Caching strategy
 * - Error handling
 *
 * @author SecureDocs Team
 */
public class DocumentRepository {

    private static volatile DocumentRepository INSTANCE;

    private final Context context;
    private final DocumentDAO documentDAO;
    private final TagDAO tagDAO;
    private final DocumentTagCrossRefDAO crossRefDAO;
    private final FileSecurityManager fileSecurityManager;
    private final Executor backgroundExecutor;

    /**
     * Private constructor for singleton pattern
     */
    private DocumentRepository(Context context, FileSecurityManager fileSecurityManager) {
        this.context = context.getApplicationContext();
        this.fileSecurityManager = fileSecurityManager;

        SecureDocsDatabase database = SecureDocsDatabase.getInstance(context);
        this.documentDAO = database.documentDAO();
        this.tagDAO = database.tagDAO();
        this.crossRefDAO = database.documentTagCrossRefDAO();

        // Use a fixed thread pool for background operations
        this.backgroundExecutor = Executors.newFixedThreadPool(2);
    }

    /**
     * Get repository instance (singleton)
     */
    public static DocumentRepository getInstance(Context context, FileSecurityManager fileSecurityManager) {
        if (INSTANCE == null) {
            synchronized (DocumentRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DocumentRepository(context, fileSecurityManager);
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Insert a new document (async)
     */
    public void insertDocument(DocumentEntity document, InsertCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                long id = documentDAO.insertDocument(document);
                Timber.d("Document inserted with ID: %d", id);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to insert document");
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Update document
     */
    public void updateDocument(DocumentEntity document) {
        backgroundExecutor.execute(() -> {
            try {
                document.markUpdated();
                documentDAO.updateDocument(document);
                Timber.d("Document updated: %s", document.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to update document");
            }
        });
    }

    /**
     * Delete document with file cleanup
     */
    public void deleteDocument(DocumentEntity document) {
        backgroundExecutor.execute(() -> {
            try {
                documentDAO.deleteDocument(document);

                // Securely delete the file
                if (document.filePath != null) {
                    File file = new File(document.filePath);
                    fileSecurityManager.secureDeleteFile(file);
                }

                // Delete encrypted copy if exists
                if (document.encryptedPath != null) {
                    File encryptedFile = new File(document.encryptedPath);
                    fileSecurityManager.secureDeleteFile(encryptedFile);
                }

                // Delete thumbnail if exists
                if (document.thumbnailPath != null) {
                    File thumbnailFile = new File(document.thumbnailPath);
                    thumbnailFile.delete();
                }

                Timber.d("Document deleted: %s", document.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to delete document");
            }
        });
    }

    /**
     * Get all documents
     */
    public LiveData<List<DocumentEntity>> getAllDocuments() {
        return documentDAO.getAllDocuments();
    }

    /**
     * Get document by ID
     */
    public LiveData<DocumentEntity> getDocumentById(long id) {
        return documentDAO.getDocumentById(id);
    }

    /**
     * Get document by ID (synchronous)
     */
    public void getDocumentByIdAsync(long id, DocumentCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                DocumentEntity document = documentDAO.getDocumentByIdSync(id);
                if (callback != null) {
                    callback.onSuccess(document);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to get document");
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Get favorite documents
     */
    public LiveData<List<DocumentEntity>> getFavoriteDocuments() {
        return documentDAO.getFavoriteDocuments();
    }

    /**
     * Get vault documents
     */
    public LiveData<List<DocumentEntity>> getVaultDocuments() {
        return documentDAO.getVaultDocuments();
    }

    /**
     * Get recently viewed documents
     */
    public LiveData<List<DocumentEntity>> getRecentDocuments() {
        return documentDAO.getRecentDocuments();
    }

    /**
     * Get documents by category
     */
    public LiveData<List<DocumentEntity>> getDocumentsByCategory(long categoryId) {
        return documentDAO.getDocumentsByCategory(categoryId);
    }

    /**
     * Search documents by name
     */
    public LiveData<List<DocumentEntity>> searchByName(String query) {
        return documentDAO.searchByName(query);
    }

    /**
     * Advanced search (name, tags, category)
     */
    public LiveData<List<DocumentEntity>> advancedSearch(String query, int limit) {
        return documentDAO.advancedSearch(query, limit);
    }

    /**
     * Toggle favorite status
     */
    public void toggleFavorite(long documentId) {
        backgroundExecutor.execute(() -> {
            try {
                DocumentEntity document = documentDAO.getDocumentByIdSync(documentId);
                if (document != null) {
                    long timestamp = System.currentTimeMillis();
                    documentDAO.updateFavoriteStatus(documentId, !document.isFavorite, timestamp);
                    Timber.d("Document favorite status toggled: %d", documentId);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to toggle favorite");
            }
        });
    }

    /**
     * Move document to vault
     */
    public void moveToVault(long documentId) {
        backgroundExecutor.execute(() -> {
            try {
                documentDAO.updateVaultStatus(documentId, true, System.currentTimeMillis());
                Timber.d("Document moved to vault: %d", documentId);
            } catch (Exception e) {
                Timber.e(e, "Failed to move to vault");
            }
        });
    }

    /**
     * Remove document from vault
     */
    public void removeFromVault(long documentId) {
        backgroundExecutor.execute(() -> {
            try {
                documentDAO.updateVaultStatus(documentId, false, System.currentTimeMillis());
                Timber.d("Document removed from vault: %d", documentId);
            } catch (Exception e) {
                Timber.e(e, "Failed to remove from vault");
            }
        });
    }

    /**
     * Mark document as viewed
     */
    public void markDocumentViewed(long documentId) {
        backgroundExecutor.execute(() -> {
            try {
                documentDAO.markDocumentViewed(documentId, System.currentTimeMillis());
            } catch (Exception e) {
                Timber.e(e, "Failed to mark document viewed");
            }
        });
    }

    /**
     * Add tag to document
     */
    public void addTagToDocument(long documentId, long tagId) {
        backgroundExecutor.execute(() -> {
            try {
                crossRefDAO.insertDocumentTagAssociation(
                        new com.securedocs.app.data.model.DocumentTagCrossRef(documentId, tagId)
                );
                tagDAO.incrementDocumentCount(tagId, System.currentTimeMillis());
                Timber.d("Tag added to document: docId=%d, tagId=%d", documentId, tagId);
            } catch (Exception e) {
                Timber.e(e, "Failed to add tag to document");
            }
        });
    }

    /**
     * Remove tag from document
     */
    public void removeTagFromDocument(long documentId, long tagId) {
        backgroundExecutor.execute(() -> {
            try {
                crossRefDAO.deleteAssociation(documentId, tagId);
                tagDAO.decrementDocumentCount(tagId, System.currentTimeMillis());
                Timber.d("Tag removed from document: docId=%d, tagId=%d", documentId, tagId);
            } catch (Exception e) {
                Timber.e(e, "Failed to remove tag from document");
            }
        });
    }

    /**
     * Get document with tags
     */
    public LiveData<DocumentWithTags> getDocumentWithTags(long documentId) {
        return documentDAO.getDocumentWithTags(documentId);
    }

    /**
     * Get storage statistics
     */
    public LiveData<Long> getTotalStorageUsed() {
        return documentDAO.getTotalStorageUsed();
    }

    /**
     * Get document count
     */
    public LiveData<Integer> getDocumentCount() {
        return documentDAO.getDocumentCount();
    }

    /**
     * Get vault document count
     */
    public LiveData<Integer> getVaultDocumentCount() {
        return documentDAO.getVaultDocumentCount();
    }

    /**
     * Callback interface for insert operations
     */
    public interface InsertCallback {
        void onSuccess(long documentId);
        void onError(Exception e);
    }

    /**
     * Callback interface for document retrieval
     */
    public interface DocumentCallback {
        void onSuccess(DocumentEntity document);
        void onError(Exception e);
    }
}

