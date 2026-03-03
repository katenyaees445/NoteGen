package com.securedocs.app.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;

/**
 * DocumentTagCrossRef - Cross-reference entity for many-to-many relationship
 * between documents and tags
 *
 * Room requires explicit join table for many-to-many relationships
 *
 * @author SecureDocs Team
 */
@Entity(
        tableName = "document_tag_cross_ref",
        primaryKeys = {"document_id", "tag_id"},
        foreignKeys = {
                @ForeignKey(
                        entity = DocumentEntity.class,
                        parentColumns = "id",
                        childColumns = "document_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = TagEntity.class,
                        parentColumns = "id",
                        childColumns = "tag_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {
                @Index("document_id"),
                @Index("tag_id")
        }
)
public class DocumentTagCrossRef {

    @ColumnInfo(name = "document_id")
    public long documentId;

    @ColumnInfo(name = "tag_id")
    public long tagId;

    /**
     * Default constructor
     */
    public DocumentTagCrossRef() {
    }

    /**
     * Constructor with IDs
     */
    public DocumentTagCrossRef(long documentId, long tagId) {
        this.documentId = documentId;
        this.tagId = tagId;
    }

    @Override
    public String toString() {
        return "DocumentTagCrossRef{" +
                "documentId=" + documentId +
                ", tagId=" + tagId +
                '}';
    }
}

