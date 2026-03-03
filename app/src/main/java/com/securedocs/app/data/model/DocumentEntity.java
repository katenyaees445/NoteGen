package com.securedocs.app.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

/**
 * DocumentEntity - Room entity for storing document metadata
 *
 * Features:
 * - Encryption-aware storage
 * - Indexed for fast search
 * - Vault support
 * - Favorites support
 * - Category and tag associations
 *
 * @author SecureDocs Team
 */
@Entity(tableName = "documents")
public class DocumentEntity implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "description")
    public String description;

    @ColumnInfo(name = "file_path")
    public String filePath;

    @ColumnInfo(name = "encrypted_path")
    public String encryptedPath;

    @ColumnInfo(name = "file_type")
    public String fileType; // pdf, image, document, text, unknown

    @ColumnInfo(name = "file_size")
    public long fileSize; // Size in bytes

    @ColumnInfo(name = "category_id")
    public Long categoryId;

    @ColumnInfo(name = "is_favorite")
    public boolean isFavorite;

    @ColumnInfo(name = "is_in_vault")
    public boolean isInVault;

    @ColumnInfo(name = "is_encrypted")
    public boolean isEncrypted;

    @ColumnInfo(name = "created_at")
    public long createdAt; // Timestamp

    @ColumnInfo(name = "updated_at")
    public long updatedAt; // Timestamp

    @ColumnInfo(name = "last_viewed_at")
    public long lastViewedAt; // For recently viewed

    @ColumnInfo(name = "view_count")
    public int viewCount; // Number of times opened

    @ColumnInfo(name = "is_locked")
    public boolean isLocked; // Additional security lock

    @ColumnInfo(name = "lock_password")
    public String lockPassword; // Encrypted password if locked

    @ColumnInfo(name = "thumbnail_path")
    public String thumbnailPath; // Path to cached thumbnail

    @ColumnInfo(name = "mime_type")
    public String mimeType; // MIME type of the file

    /**
     * Default constructor
     */
    public DocumentEntity() {
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.isFavorite = false;
        this.isInVault = false;
        this.isEncrypted = true;
        this.isLocked = false;
        this.viewCount = 0;
    }

    /**
     * Constructor with basic details
     */
    public DocumentEntity(String name, String filePath, String fileType, long fileSize) {
        this();
        this.name = name;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
    }

    /**
     * Update timestamp on modification
     */
    public void markUpdated() {
        this.updatedAt = System.currentTimeMillis();
    }

    /**
     * Update last viewed timestamp
     */
    public void markViewed() {
        this.lastViewedAt = System.currentTimeMillis();
        this.viewCount++;
    }

    /**
     * Move document to vault
     */
    public void moveToVault() {
        this.isInVault = true;
        this.markUpdated();
    }

    /**
     * Remove document from vault
     */
    public void removeFromVault() {
        this.isInVault = false;
        this.markUpdated();
    }

    /**
     * Toggle favorite status
     */
    public void toggleFavorite() {
        this.isFavorite = !this.isFavorite;
        this.markUpdated();
    }

    @Override
    public String toString() {
        return "DocumentEntity{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", fileType='" + fileType + '\'' +
                ", fileSize=" + fileSize +
                ", isFavorite=" + isFavorite +
                ", isInVault=" + isInVault +
                ", isEncrypted=" + isEncrypted +
                ", createdAt=" + createdAt +
                '}';
    }
}

