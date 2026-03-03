package com.securedocs.app.data.model;

import androidx.room.Embedded;
import androidx.room.Junction;
import androidx.room.Relation;

import java.io.Serializable;
import java.util.List;

/**
 * DocumentWithTags - Relation model combining Document with all its associated Tags
 *
 * @author SecureDocs Team
 */
public class DocumentWithTags implements Serializable {

    @Embedded
    public DocumentEntity document;

    @Relation(
            parentColumn = "id",
            entityColumn = "id",
            associateBy = @Junction(
                    value = DocumentTagCrossRef.class,
                    parentColumn = "document_id",
                    entityColumn = "tag_id"
            )
    )
    public List<TagEntity> tags;

    public DocumentWithTags() {
    }

    public DocumentWithTags(DocumentEntity document, List<TagEntity> tags) {
        this.document = document;
        this.tags = tags;
    }

    @Override
    public String toString() {
        return "DocumentWithTags{" +
                "document=" + document +
                ", tags=" + (tags != null ? tags.size() : 0) + " tags" +
                '}';
    }
}

