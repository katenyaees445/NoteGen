package com.securedocs.app.data.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import java.io.Serializable;
import java.util.List;

/**
 * DocumentWithCategory - Relation model combining Document with its Category
 *
 * @author SecureDocs Team
 */
public class DocumentWithCategory implements Serializable {

    @Embedded
    public DocumentEntity document;

    @Relation(
            parentColumn = "category_id",
            entityColumn = "id"
    )
    public CategoryEntity category;

    public DocumentWithCategory() {
    }

    public DocumentWithCategory(DocumentEntity document, CategoryEntity category) {
        this.document = document;
        this.category = category;
    }

    @Override
    public String toString() {
        return "DocumentWithCategory{" +
                "document=" + document +
                ", category=" + (category != null ? category.name : "null") +
                '}';
    }
}

