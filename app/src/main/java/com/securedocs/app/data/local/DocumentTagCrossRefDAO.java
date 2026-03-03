package com.securedocs.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import com.securedocs.app.data.model.DocumentTagCrossRef;

import java.util.List;

/**
 * DocumentTagCrossRefDAO - Data Access Object for Document-Tag relationships
 *
 * Features:
 * - Tag association management
 * - Many-to-many relationship handling
 * - Batch operations
 *
 * @author SecureDocs Team
 */
@Dao
public interface DocumentTagCrossRefDAO {

    /**
     * Associate a tag with a document
     */
    @Insert
    long insertDocumentTagAssociation(DocumentTagCrossRef crossRef);

    /**
     * Associate multiple tags with documents
     */
    @Insert
    long[] insertDocumentTagAssociations(DocumentTagCrossRef... crossRefs);

    /**
     * Remove tag association from document
     */
    @Delete
    int deleteDocumentTagAssociation(DocumentTagCrossRef crossRef);

    /**
     * Get all tags for a document
     */
    @Query(
            "SELECT tag_id FROM document_tag_cross_ref " +
                    "WHERE document_id = :documentId"
    )
    LiveData<List<Long>> getTagIdsForDocument(long documentId);

    /**
     * Get all documents with a specific tag
     */
    @Query(
            "SELECT document_id FROM document_tag_cross_ref " +
                    "WHERE tag_id = :tagId"
    )
    LiveData<List<Long>> getDocumentIdsForTag(long tagId);

    /**
     * Remove all tags from a document
     */
    @Query("DELETE FROM document_tag_cross_ref WHERE document_id = :documentId")
    int removeAllTagsFromDocument(long documentId);

    /**
     * Remove all documents from a tag
     */
    @Query("DELETE FROM document_tag_cross_ref WHERE tag_id = :tagId")
    int removeAllDocumentsFromTag(long tagId);

    /**
     * Delete specific tag association
     */
    @Query("DELETE FROM document_tag_cross_ref WHERE document_id = :documentId AND tag_id = :tagId")
    int deleteAssociation(long documentId, long tagId);

    /**
     * Check if document has tag
     */
    @Query(
            "SELECT COUNT(*) > 0 FROM document_tag_cross_ref " +
                    "WHERE document_id = :documentId AND tag_id = :tagId"
    )
    LiveData<Boolean> hasTag(long documentId, long tagId);

    /**
     * Get count of tags for document
     */
    @Query(
            "SELECT COUNT(*) FROM document_tag_cross_ref " +
                    "WHERE document_id = :documentId"
    )
    LiveData<Integer> getTagCountForDocument(long documentId);

    /**
     * Get count of documents for tag
     */
    @Query(
            "SELECT COUNT(*) FROM document_tag_cross_ref " +
                    "WHERE tag_id = :tagId"
    )
    LiveData<Integer> getDocumentCountForTag(long tagId);

    /**
     * Clear all associations
     */
    @Query("DELETE FROM document_tag_cross_ref")
    void clearAllAssociations();
}

