package com.securedocs.app.data.repository;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.securedocs.app.data.local.CategoryDAO;
import com.securedocs.app.data.local.DocumentDAO;
import com.securedocs.app.data.local.SecureDocsDatabase;

import com.securedocs.app.data.model.CategoryEntity;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import timber.log.Timber;

/**
 * CategoryRepository - Single source of truth for category data
 *
 * Features:
 * - Category CRUD operations
 * - Document count synchronization
 * - Background thread handling
 * - System category protection
 *
 * @author SecureDocs Team
 */
public class CategoryRepository {

    private static volatile CategoryRepository INSTANCE;

    private final Context context;
    private final CategoryDAO categoryDAO;
    private final DocumentDAO documentDAO;
    private final Executor backgroundExecutor;

    /**
     * Private constructor for singleton pattern
     */
    private CategoryRepository(Context context) {
        this.context = context.getApplicationContext();

        SecureDocsDatabase database = SecureDocsDatabase.getInstance(context);
        this.categoryDAO = database.categoryDAO();
        this.documentDAO = database.documentDAO();
        this.backgroundExecutor = Executors.newFixedThreadPool(2);
    }

    /**
     * Get repository instance (singleton)
     */
    public static CategoryRepository getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (CategoryRepository.class) {
                if (INSTANCE == null) {
                    INSTANCE = new CategoryRepository(context);
                }
            }
        }
        return INSTANCE;
    }

    /**
     * Insert a new category (async)
     */
    public void insertCategory(CategoryEntity category, InsertCallback callback) {
        backgroundExecutor.execute(() -> {
            try {
                long id = categoryDAO.insertCategory(category);
                Timber.d("Category inserted with ID: %d", id);
                if (callback != null) {
                    callback.onSuccess(id);
                }
            } catch (Exception e) {
                Timber.e(e, "Failed to insert category");
                if (callback != null) {
                    callback.onError(e);
                }
            }
        });
    }

    /**
     * Update category
     */
    public void updateCategory(CategoryEntity category) {
        backgroundExecutor.execute(() -> {
            try {
                category.markUpdated();
                categoryDAO.updateCategory(category);
                Timber.d("Category updated: %s", category.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to update category");
            }
        });
    }

    /**
     * Delete category (only if not system category)
     */
    public void deleteCategory(CategoryEntity category) {
        backgroundExecutor.execute(() -> {
            try {
                if (category.isSystem) {
                    Timber.w("Cannot delete system category: %s", category.name);
                    return;
                }
                categoryDAO.deleteCategory(category);
                Timber.d("Category deleted: %s", category.name);
            } catch (Exception e) {
                Timber.e(e, "Failed to delete category");
            }
        });
    }

    /**
     * Get all categories
     */
    public LiveData<List<CategoryEntity>> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    /**
     * Get category by ID
     */
    public LiveData<CategoryEntity> getCategoryById(long id) {
        return categoryDAO.getCategoryById(id);
    }

    /**
     * Get system categories
     */
    public LiveData<List<CategoryEntity>> getSystemCategories() {
        return categoryDAO.getSystemCategories();
    }

    /**
     * Get user categories
     */
    public LiveData<List<CategoryEntity>> getUserCategories() {
        return categoryDAO.getUserCategories();
    }

    /**
     * Get root categories
     */
    public LiveData<List<CategoryEntity>> getRootCategories() {
        return categoryDAO.getRootCategories();
    }

    /**
     * Search categories by name
     */
    public LiveData<List<CategoryEntity>> searchByName(String query) {
        return categoryDAO.searchByName(query);
    }

    /**
     * Get categories with documents
     */
    public LiveData<List<CategoryEntity>> getCategoriesWithDocuments() {
        return categoryDAO.getCategoriesWithDocuments();
    }

    /**
     * Get category count
     */
    public LiveData<Integer> getCategoryCount() {
        return categoryDAO.getCategoryCount();
    }

    /**
     * Increment category document count
     */
    public void incrementDocumentCount(long categoryId) {
        backgroundExecutor.execute(() -> {
            try {
                categoryDAO.incrementDocumentCount(categoryId, System.currentTimeMillis());
            } catch (Exception e) {
                Timber.e(e, "Failed to increment document count");
            }
        });
    }

    /**
     * Decrement category document count
     */
    public void decrementDocumentCount(long categoryId) {
        backgroundExecutor.execute(() -> {
            try {
                categoryDAO.decrementDocumentCount(categoryId, System.currentTimeMillis());
            } catch (Exception e) {
                Timber.e(e, "Failed to decrement document count");
            }
        });
    }

    /**
     * Callback interface for insert operations
     */
    public interface InsertCallback {
        void onSuccess(long categoryId);
        void onError(Exception e);
    }
}

