package com.securedocs.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.securedocs.app.data.model.TagEntity;

import java.util.List;

/**
 * TagDAO - Data Access Object for Tag operations
 *
 * Features:
 * - Tag CRUD operations
 * - Document count management
 * - Search and filtering
 * - Flexible tagging system
 *
 * @author SecureDocs Team
 */
@Dao
public interface TagDAO {

    /**
     * Insert a new tag
     */
    @Insert
    long insertTag(TagEntity tag);

    /**
     * Insert multiple tags
     */
    @Insert
    long[] insertTags(TagEntity... tags);

    /**
     * Update existing tag
     */
    @Update
    int updateTag(TagEntity tag);

    /**
     * Delete a tag
     */
    @Delete
    int deleteTag(TagEntity tag);

    /**
     * Get all tags
     */
    @Query("SELECT * FROM tags ORDER BY name ASC")
    LiveData<List<TagEntity>> getAllTags();

    /**
     * Get tag by ID
     */
    @Query("SELECT * FROM tags WHERE id = :id")
    LiveData<TagEntity> getTagById(long id);

    /**
     * Get tag by ID (synchronous)
     */
    @Query("SELECT * FROM tags WHERE id = :id")
    TagEntity getTagByIdSync(long id);

    /**
     * Get tag by name
     */
    @Query("SELECT * FROM tags WHERE name = :name")
    LiveData<TagEntity> getTagByName(String name);

    /**
     * Get tag count
     */
    @Query("SELECT COUNT(*) FROM tags")
    LiveData<Integer> getTagCount();

    /**
     * Get popular tags (most used)
     */
    @Query("SELECT * FROM tags WHERE document_count > 0 ORDER BY document_count DESC LIMIT :limit")
    LiveData<List<TagEntity>> getPopularTags(int limit);

    /**
     * Get all tags sorted by usage
     */
    @Query("SELECT * FROM tags ORDER BY document_count DESC, name ASC")
    LiveData<List<TagEntity>> getTagsSortedByUsage();

    /**
     * Search tags by name
     */
    @Query("SELECT * FROM tags WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    LiveData<List<TagEntity>> searchByName(String searchQuery);

    /**
     * Get unused tags (document_count = 0)
     */
    @Query("SELECT * FROM tags WHERE document_count = 0 ORDER BY name ASC")
    LiveData<List<TagEntity>> getUnusedTags();

    /**
     * Update tag document count
     */
    @Query("UPDATE tags SET document_count = :count WHERE id = :tagId")
    void updateDocumentCount(long tagId, int count);

    /**
     * Increment tag document count
     */
    @Query("UPDATE tags SET document_count = document_count + 1, updated_at = :timestamp WHERE id = :tagId")
    void incrementDocumentCount(long tagId, long timestamp);

    /**
     * Decrement tag document count
     */
    @Query("UPDATE tags SET document_count = CASE WHEN document_count > 0 THEN document_count - 1 ELSE 0 END, updated_at = :timestamp WHERE id = :tagId")
    void decrementDocumentCount(long tagId, long timestamp);

    /**
     * Delete unused tags (cleanup)
     */
    @Query("DELETE FROM tags WHERE document_count = 0")
    int deleteUnusedTags();

    /**
     * Clear all tags
     */
    @Query("DELETE FROM tags")
    void clearAllTags();

    /**
     * Delete tag by ID
     */
    @Query("DELETE FROM tags WHERE id = :tagId")
    int deleteTagById(long tagId);

    /**
     * Get tags for a specific document
     */
    @Query(
            "SELECT t.* FROM tags t " +
                    "INNER JOIN document_tag_cross_ref dtc ON t.id = dtc.tag_id " +
                    "WHERE dtc.document_id = :documentId " +
                    "ORDER BY t.name ASC"
    )
    LiveData<List<TagEntity>> getTagsForDocument(long documentId);

    /**
     * Get tags for a document (synchronous)
     */
    @Query(
            "SELECT t.* FROM tags t " +
                    "INNER JOIN document_tag_cross_ref dtc ON t.id = dtc.tag_id " +
                    "WHERE dtc.document_id = :documentId " +
                    "ORDER BY t.name ASC"
    )
    List<TagEntity> getTagsForDocumentSync(long documentId);
}

