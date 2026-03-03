package com.securedocs.app.data.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.securedocs.app.data.model.CategoryEntity;

import java.util.List;

/**
 * CategoryDAO - Data Access Object for Category operations
 *
 * Features:
 * - Category CRUD operations
 * - Hierarchical queries
 * - Document count management
 * - System category protection
 *
 * @author SecureDocs Team
 */
@Dao
public interface CategoryDAO {

    /**
     * Insert a new category
     */
    @Insert
    long insertCategory(CategoryEntity category);

    /**
     * Insert multiple categories
     */
    @Insert
    long[] insertCategories(CategoryEntity... categories);

    /**
     * Update existing category
     */
    @Update
    int updateCategory(CategoryEntity category);

    /**
     * Delete a category
     */
    @Delete
    int deleteCategory(CategoryEntity category);

    /**
     * Get all categories
     */
    @Query("SELECT * FROM categories ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getAllCategories();

    /**
     * Get category by ID
     */
    @Query("SELECT * FROM categories WHERE id = :id")
    LiveData<CategoryEntity> getCategoryById(long id);

    /**
     * Get category by ID (synchronous)
     */
    @Query("SELECT * FROM categories WHERE id = :id")
    CategoryEntity getCategoryByIdSync(long id);

    /**
     * Get category by name
     */
    @Query("SELECT * FROM categories WHERE name = :name")
    LiveData<CategoryEntity> getCategoryByName(String name);

    /**
     * Get all system categories
     */
    @Query("SELECT * FROM categories WHERE is_system = 1 ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getSystemCategories();

    /**
     * Get all user-created categories
     */
    @Query("SELECT * FROM categories WHERE is_system = 0 ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getUserCategories();

    /**
     * Get subcategories of a parent category
     */
    @Query("SELECT * FROM categories WHERE parent_id = :parentId ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getSubcategories(long parentId);

    /**
     * Get root categories (no parent)
     */
    @Query("SELECT * FROM categories WHERE parent_id IS NULL ORDER BY name ASC")
    LiveData<List<CategoryEntity>> getRootCategories();

    /**
     * Get category count
     */
    @Query("SELECT COUNT(*) FROM categories")
    LiveData<Integer> getCategoryCount();

    /**
     * Update category document count
     */
    @Query("UPDATE categories SET document_count = :count WHERE id = :categoryId")
    void updateDocumentCount(long categoryId, int count);

    /**
     * Increment category document count
     */
    @Query("UPDATE categories SET document_count = document_count + 1, updated_at = :timestamp WHERE id = :categoryId")
    void incrementDocumentCount(long categoryId, long timestamp);

    /**
     * Decrement category document count
     */
    @Query("UPDATE categories SET document_count = CASE WHEN document_count > 0 THEN document_count - 1 ELSE 0 END, updated_at = :timestamp WHERE id = :categoryId")
    void decrementDocumentCount(long categoryId, long timestamp);

    /**
     * Clear all non-system categories
     */
    @Query("DELETE FROM categories WHERE is_system = 0")
    int clearUserCategories();

    /**
     * Clear all categories (including system)
     */
    @Query("DELETE FROM categories")
    void clearAllCategories();

    /**
     * Delete category by ID (only if not system)
     */
    @Query("DELETE FROM categories WHERE id = :categoryId AND is_system = 0")
    int deleteCategoryIfNotSystem(long categoryId);

    /**
     * Search categories by name
     */
    @Query("SELECT * FROM categories WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    LiveData<List<CategoryEntity>> searchByName(String searchQuery);

    /**
     * Get categories with document count > 0
     */
    @Query("SELECT * FROM categories WHERE document_count > 0 ORDER BY document_count DESC")
    LiveData<List<CategoryEntity>> getCategoriesWithDocuments();
}

