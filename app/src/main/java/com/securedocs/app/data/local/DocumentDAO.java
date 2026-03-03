package com.securedocs.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.securedocs.app.data.model.DocumentEntity;
import com.securedocs.app.data.model.DocumentWithCategory;
import com.securedocs.app.data.model.DocumentWithTags;

import java.util.List;

/**
 * DocumentDAO - Data Access Object for Document operations
 *
 * Features:
 * - CRUD operations
 * - Advanced queries (search, filtering)
 * - Indexed search for performance
 * - Transaction support
 * - LiveData for reactive updates
 *
 * @author SecureDocs Team
 */
@Dao
public interface DocumentDAO {

    /**
     * Insert a new document
     */
    @Insert
    long insertDocument(DocumentEntity document);

    /**
     * Insert multiple documents
     */
    @Insert
    long[] insertDocuments(DocumentEntity... documents);

    /**
     * Update existing document
     */
    @Update
    int updateDocument(DocumentEntity document);

    /**
     * Update multiple documents
     */
    @Update
    int updateDocuments(DocumentEntity... documents);

    /**
     * Delete a document
     */
    @Delete
    int deleteDocument(DocumentEntity document);

    /**
     * Delete multiple documents
     */
    @Delete
    int deleteDocuments(DocumentEntity... documents);

    /**
     * Get all documents
     */
    @Query("SELECT * FROM documents ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getAllDocuments();

    /**
     * Get document by ID
     */
    @Query("SELECT * FROM documents WHERE id = :id")
    LiveData<DocumentEntity> getDocumentById(long id);

    /**
     * Get document by ID (non-live, for immediate access)
     */
    @Query("SELECT * FROM documents WHERE id = :id")
    DocumentEntity getDocumentByIdSync(long id);

    /**
     * Get all favorite documents
     */
    @Query("SELECT * FROM documents WHERE is_favorite = 1 ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getFavoriteDocuments();

    /**
     * Get all documents in vault
     */
    @Query("SELECT * FROM documents WHERE is_in_vault = 1 ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getVaultDocuments();

    /**
     * Get recently viewed documents (last 10)
     */
    @Query("SELECT * FROM documents WHERE last_viewed_at > 0 ORDER BY last_viewed_at DESC LIMIT 10")
    LiveData<List<DocumentEntity>> getRecentDocuments();

    /**
     * Get documents by category
     */
    @Query("SELECT * FROM documents WHERE category_id = :categoryId ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getDocumentsByCategory(long categoryId);

    /**
     * Get documents by file type
     */
    @Query("SELECT * FROM documents WHERE file_type = :fileType ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getDocumentsByType(String fileType);

    /**
     * Search documents by name (indexed)
     */
    @Query("SELECT * FROM documents WHERE name LIKE '%' || :searchQuery || '%' ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> searchByName(String searchQuery);

    /**
     * Advanced search by name, tags, and category
     */
    @Query(
            "SELECT DISTINCT d.* FROM documents d " +
                    "LEFT JOIN categories c ON d.category_id = c.id " +
                    "LEFT JOIN document_tag_cross_ref dtc ON d.id = dtc.document_id " +
                    "LEFT JOIN tags t ON dtc.tag_id = t.id " +
                    "WHERE d.name LIKE '%' || :query || '%' " +
                    "OR c.name LIKE '%' || :query || '%' " +
                    "OR t.name LIKE '%' || :query || '%' " +
                    "ORDER BY d.updated_at DESC " +
                    "LIMIT :limit"
    )
    LiveData<List<DocumentEntity>> advancedSearch(String query, int limit);

    /**
     * Get documents with category information
     */
    @Transaction
    @Query("SELECT * FROM documents ORDER BY updated_at DESC")
    LiveData<List<DocumentWithCategory>> getDocumentsWithCategories();

    /**
     * Get document with all tags
     */
    @Transaction
    @Query("SELECT * FROM documents WHERE id = :documentId")
    LiveData<DocumentWithTags> getDocumentWithTags(long documentId);

    /**
     * Get all documents with tags
     */
    @Transaction
    @Query("SELECT * FROM documents ORDER BY updated_at DESC")
    LiveData<List<DocumentWithTags>> getAllDocumentsWithTags();

    /**
     * Get count of all documents
     */
    @Query("SELECT COUNT(*) FROM documents")
    LiveData<Integer> getDocumentCount();

    /**
     * Get count of vault documents
     */
    @Query("SELECT COUNT(*) FROM documents WHERE is_in_vault = 1")
    LiveData<Integer> getVaultDocumentCount();

    /**
     * Get count of favorite documents
     */
    @Query("SELECT COUNT(*) FROM documents WHERE is_favorite = 1")
    LiveData<Integer> getFavoriteCount();

    /**
     * Get total storage used (sum of file sizes)
     */
    @Query("SELECT SUM(file_size) FROM documents")
    LiveData<Long> getTotalStorageUsed();

    /**
     * Get encrypted documents count
     */
    @Query("SELECT COUNT(*) FROM documents WHERE is_encrypted = 1")
    LiveData<Integer> getEncryptedDocumentCount();

    /**
     * Get documents by date range
     */
    @Query(
            "SELECT * FROM documents " +
                    "WHERE created_at BETWEEN :startDate AND :endDate " +
                    "ORDER BY created_at DESC"
    )
    LiveData<List<DocumentEntity>> getDocumentsByDateRange(long startDate, long endDate);

    /**
     * Get locked documents (additional security)
     */
    @Query("SELECT * FROM documents WHERE is_locked = 1 ORDER BY updated_at DESC")
    LiveData<List<DocumentEntity>> getLockedDocuments();

    /**
     * Update favorite status
     */
    @Query("UPDATE documents SET is_favorite = :isFavorite, updated_at = :timestamp WHERE id = :documentId")
    void updateFavoriteStatus(long documentId, boolean isFavorite, long timestamp);

    /**
     * Update vault status
     */
    @Query("UPDATE documents SET is_in_vault = :isInVault, updated_at = :timestamp WHERE id = :documentId")
    void updateVaultStatus(long documentId, boolean isInVault, long timestamp);

    /**
     * Mark document as viewed
     */
    @Query("UPDATE documents SET last_viewed_at = :timestamp, view_count = view_count + 1 WHERE id = :documentId")
    void markDocumentViewed(long documentId, long timestamp);

    /**
     * Delete old documents (for cleanup)
     */
    @Query("DELETE FROM documents WHERE updated_at < :olderThan")
    int deleteDocumentsOlderThan(long olderThan);

    /**
     * Clear all documents (use with caution)
     */
    @Query("DELETE FROM documents")
    void clearAllDocuments();

    /**
     * Batch delete documents by ID
     */
    @Query("DELETE FROM documents WHERE id IN (:documentIds)")
    int deleteDocumentsByIds(List<Long> documentIds);
}

