package com.securedocs.app.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * TagEntity - Room entity for flexible document tagging
 *
 * Features:
 * - Flexible tagging system
 * - Fast search and filtering
 * - Document count tracking
 * - Usage statistics
 *
 * @author SecureDocs Team
 */
@Entity(tableName = "tags")
public class TagEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "color")
    public String color; // Hex color code for UI

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    @ColumnInfo(name = "document_count")
    public int documentCount; // Number of documents with this tag

    /**
     * Default constructor
     */
    public TagEntity() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.documentCount = 0;
    }

    /**
     * Constructor with basic details
     */
    public TagEntity(String name) {
        this();
        this.name = name;
        this.color = "#FF6200EE"; // Default Material 3 primary color
    }

    /**
     * Constructor with color
     */
    public TagEntity(String name, String color) {
        this(name);
        this.color = color;
    }

    /**
     * Update timestamp on modification
     */
    public void markUpdated() {
        this.updatedAt = System.currentTimeMillis();
    }

    /**
     * Increment document count
     */
    public void incrementDocumentCount() {
        this.documentCount++;
        this.markUpdated();
    }

    /**
     * Decrement document count
     */
    public void decrementDocumentCount() {
        if (this.documentCount > 0) {
            this.documentCount--;
            this.markUpdated();
        }
    }

    @Override
    public String toString() {
        return "TagEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", color='" + color + '\'' +
                ", documentCount=" + documentCount +
                '}';
    }
}

