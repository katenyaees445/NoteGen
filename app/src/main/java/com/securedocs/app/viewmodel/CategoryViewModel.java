package com.securedocs.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.securedocs.app.data.model.CategoryEntity;
import com.securedocs.app.data.repository.CategoryRepository;

import java.util.List;

import timber.log.Timber;

/**
 * CategoryViewModel - ViewModel for category management
 *
 * Responsibilities:
 * - Category CRUD operations
 * - Category filtering
 * - Category selection
 *
 * @author SecureDocs Team
 */
public class CategoryViewModel extends AndroidViewModel {

    private final CategoryRepository categoryRepository;

    // LiveData
    private final LiveData<List<CategoryEntity>> allCategories;
    private final LiveData<List<CategoryEntity>> systemCategories;
    private final LiveData<List<CategoryEntity>> userCategories;
    private final LiveData<Integer> categoryCount;

    // Selected category
    private final MutableLiveData<CategoryEntity> selectedCategory = new MutableLiveData<>();

    // State
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public CategoryViewModel(@NonNull Application application) {
        super(application);

        // Initialize repository
        this.categoryRepository = CategoryRepository.getInstance(application);

        // Initialize LiveData
        this.allCategories = categoryRepository.getAllCategories();
        this.systemCategories = categoryRepository.getSystemCategories();
        this.userCategories = categoryRepository.getUserCategories();
        this.categoryCount = categoryRepository.getCategoryCount();

        Timber.d("CategoryViewModel initialized");
    }

    /**
     * Get all categories
     */
    public LiveData<List<CategoryEntity>> getAllCategories() {
        return allCategories;
    }

    /**
     * Get system categories
     */
    public LiveData<List<CategoryEntity>> getSystemCategories() {
        return systemCategories;
    }

    /**
     * Get user categories
     */
    public LiveData<List<CategoryEntity>> getUserCategories() {
        return userCategories;
    }

    /**
     * Get category count
     */
    public LiveData<Integer> getCategoryCount() {
        return categoryCount;
    }

    /**
     * Create new category
     */
    public void createCategory(String name, String color, String icon) {
        try {
            isLoading.setValue(true);

            CategoryEntity category = new CategoryEntity(name, color, icon, false);
            categoryRepository.insertCategory(category, new CategoryRepository.InsertCallback() {
                @Override
                public void onSuccess(long categoryId) {
                    isLoading.setValue(false);
                    Timber.d("Category created: %s (ID: %d)", name, categoryId);
                }

                @Override
                public void onError(Exception e) {
                    isLoading.setValue(false);
                    errorMessage.setValue("Failed to create category");
                    Timber.e(e, "Failed to create category");
                }
            });

        } catch (Exception e) {
            isLoading.setValue(false);
            errorMessage.setValue("Error creating category");
            Timber.e(e, "Error creating category");
        }
    }

    /**
     * Update category
     */
    public void updateCategory(CategoryEntity category) {
        try {
            isLoading.setValue(true);
            categoryRepository.updateCategory(category);
            isLoading.setValue(false);
            Timber.d("Category updated: %s", category.name);
        } catch (Exception e) {
            isLoading.setValue(false);
            errorMessage.setValue("Failed to update category");
            Timber.e(e, "Failed to update category");
        }
    }

    /**
     * Delete category
     */
    public void deleteCategory(CategoryEntity category) {
        try {
            if (category.isSystem) {
                errorMessage.setValue("Cannot delete system categories");
                Timber.w("Attempted to delete system category: %s", category.name);
                return;
            }

            isLoading.setValue(true);
            categoryRepository.deleteCategory(category);
            isLoading.setValue(false);
            Timber.d("Category deleted: %s", category.name);
        } catch (Exception e) {
            isLoading.setValue(false);
            errorMessage.setValue("Failed to delete category");
            Timber.e(e, "Failed to delete category");
        }
    }

    /**
     * Get selected category
     */
    public LiveData<CategoryEntity> getSelectedCategory() {
        return selectedCategory;
    }

    /**
     * Select category
     */
    public void selectCategory(CategoryEntity category) {
        selectedCategory.setValue(category);
    }

    /**
     * Get error messages
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    /**
     * Clear error message
     */
    public void clearError() {
        errorMessage.setValue(null);
    }

    /**
     * Get loading state
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
}

