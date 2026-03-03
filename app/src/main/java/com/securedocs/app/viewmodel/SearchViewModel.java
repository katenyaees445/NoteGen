package com.securedocs.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.securedocs.app.data.model.DocumentEntity;
import com.securedocs.app.data.model.TagEntity;
import com.securedocs.app.data.repository.DocumentRepository;
import com.securedocs.app.data.repository.TagRepository;
import com.securedocs.app.utils.FileSecurityManager;

import java.util.ArrayList;
import java.util.List;

import timber.log.Timber;

/**
 * SearchViewModel - ViewModel for search functionality
 *
 * Responsibilities:
 * - Document search
 * - Tag suggestions
 * - Search history
 * - Filter management
 *
 * @author SecureDocs Team
 */
public class SearchViewModel extends AndroidViewModel {

    private final DocumentRepository documentRepository;
    private final TagRepository tagRepository;

    // Search query
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>();

    // Search results
    private final MutableLiveData<List<DocumentEntity>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<List<TagEntity>> tagSuggestions = new MutableLiveData<>();

    // Popular tags
    private final LiveData<List<TagEntity>> popularTags;

    // State
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // Search history
    private final MutableLiveData<List<String>> searchHistory = new MutableLiveData<>(new ArrayList<>());

    public SearchViewModel(@NonNull Application application) {
        super(application);

        // Initialize repositories
        this.documentRepository = DocumentRepository.getInstance(
                application,
                new FileSecurityManager(application)
        );
        this.tagRepository = TagRepository.getInstance(application);

        // Initialize LiveData
        this.popularTags = tagRepository.getPopularTags(10);

        Timber.d("SearchViewModel initialized");
    }

    /**
     * Perform search
     */
    public void search(String query) {
        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(null);
            searchQuery.setValue("");
            return;
        }

        searchQuery.setValue(query);
        isLoading.setValue(true);

        // Add to search history
        addToSearchHistory(query);

        // Perform advanced search
        documentRepository.advancedSearch(query, 100).observeForever(results -> {
            searchResults.setValue(results);
            isLoading.setValue(false);

            if (results != null && results.size() > 0) {
                Timber.d("Search found %d results for: %s", results.size(), query);
            } else {
                Timber.d("No results found for: %s", query);
            }
        });
    }

    /**
     * Get search results
     */
    public LiveData<List<DocumentEntity>> getSearchResults() {
        return searchResults;
    }

    /**
     * Get popular tags
     */
    public LiveData<List<TagEntity>> getPopularTags() {
        return popularTags;
    }

    /**
     * Get tag suggestions based on query
     */
    public void getTagSuggestions(String query) {
        if (query == null || query.trim().isEmpty()) {
            tagSuggestions.setValue(null);
            return;
        }

        tagRepository.searchByName(query).observeForever(tags -> {
            tagSuggestions.setValue(tags);
        });
    }

    /**
     * Get tag suggestions
     */
    public LiveData<List<TagEntity>> getTagSuggestions() {
        return tagSuggestions;
    }

    /**
     * Add search to history
     */
    private void addToSearchHistory(String query) {
        try {
            List<String> history = searchHistory.getValue();
            if (history == null) {
                history = new ArrayList<>();
            }

            // Remove if already exists (avoid duplicates)
            history.remove(query);

            // Add to beginning
            history.add(0, query);

            // Keep only last 10 searches
            if (history.size() > 10) {
                history = history.subList(0, 10);
            }

            searchHistory.setValue(history);

        } catch (Exception e) {
            Timber.e(e, "Error adding to search history");
        }
    }

    /**
     * Get search history
     */
    public LiveData<List<String>> getSearchHistory() {
        return searchHistory;
    }

    /**
     * Clear search history
     */
    public void clearSearchHistory() {
        try {
            searchHistory.setValue(new ArrayList<>());
            Timber.d("Search history cleared");
        } catch (Exception e) {
            Timber.e(e, "Error clearing search history");
        }
    }

    /**
     * Get search query
     */
    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }

    /**
     * Clear search
     */
    public void clearSearch() {
        searchQuery.setValue("");
        searchResults.setValue(null);
    }

    /**
     * Get loading state
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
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
}

