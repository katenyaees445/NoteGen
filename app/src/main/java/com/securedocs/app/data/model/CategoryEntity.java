package com.securedocs.app.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * CategoryEntity - Room entity for document categories/folders
 *
 * Features:
 * - Hierarchical organization
 * - Color coding for UI
 * - Icon support
 * - Document count tracking
 *
 * @author SecureDocs Team
 */
@Entity(tableName = "categories")
public class CategoryEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "color")
    public String color; // Hex color code for UI

    @ColumnInfo(name = "icon")
    public String icon; // Icon identifier or path

    @ColumnInfo(name = "parent_id")
    public Long parentId; // For hierarchical categories (nullable)

    @ColumnInfo(name = "created_at")
    public long createdAt;

    @ColumnInfo(name = "updated_at")
    public long updatedAt;

    @ColumnInfo(name = "is_system")
    public boolean isSystem; // System categories cannot be deleted

    @ColumnInfo(name = "document_count")
    public int documentCount; // Cached count for performance

    /**
     * Default constructor
     */
    public CategoryEntity() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isSystem = false;
        this.documentCount = 0;
    }

    /**
     * Constructor with basic details
     */
    public CategoryEntity(String name, String color, String icon) {
        this();
        this.name = name;
        this.color = color;
        this.icon = icon;
    }

    /**
     * Constructor for system categories
     */
    public CategoryEntity(String name, String color, String icon, boolean isSystem) {
        this(name, color, icon);
        this.isSystem = isSystem;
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

    /**
     * Check if this is a system category
     */
    public boolean isSystemCategory() {
        return isSystem;
    }

    @Override
    public String toString() {
        return "CategoryEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", color='" + color + '\'' +
                ", documentCount=" + documentCount +
                ", isSystem=" + isSystem +
                '}';
    }
}

