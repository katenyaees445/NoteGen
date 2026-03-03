package com.securedocs.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.securedocs.app.data.model.DocumentEntity;
import com.securedocs.app.data.repository.DocumentRepository;
import com.securedocs.app.security.SecurityManager;
import com.securedocs.app.utils.FileSecurityManager;

import java.util.List;

import timber.log.Timber;

/**
 * DocumentViewModel - ViewModel for document management
 *
 * Responsibilities:
 * - Document CRUD operations
 * - Search and filtering
 * - LiveData management
 * - Business logic
 *
 * @author SecureDocs Team
 */
public class DocumentViewModel extends AndroidViewModel {

    private final DocumentRepository documentRepository;
    private final SecurityManager securityManager;
    private final FileSecurityManager fileSecurityManager;

    // LiveData
    private final LiveData<List<DocumentEntity>> allDocuments;
    private final LiveData<List<DocumentEntity>> favoriteDocuments;
    private final LiveData<List<DocumentEntity>> recentDocuments;
    private final LiveData<Integer> documentCount;
    private final LiveData<Integer> vaultCount;
    private final LiveData<Long> totalStorage;

    // Search query
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>();
    private final MutableLiveData<List<DocumentEntity>> searchResults = new MutableLiveData<>();

    // Single document
    private final MutableLiveData<DocumentEntity> selectedDocument = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    // Loading state
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public DocumentViewModel(@NonNull Application application) {
        super(application);

        // Initialize repositories
        this.documentRepository = DocumentRepository.getInstance(
                application,
                new FileSecurityManager(application)
        );
        this.securityManager = SecurityManager.getInstance(
                application,
                null,
                new FileSecurityManager(application)
        );
        this.fileSecurityManager = new FileSecurityManager(application);

        // Initialize LiveData
        this.allDocuments = documentRepository.getAllDocuments();
        this.favoriteDocuments = documentRepository.getFavoriteDocuments();
        this.recentDocuments = documentRepository.getRecentDocuments();
        this.documentCount = documentRepository.getDocumentCount();
        this.vaultCount = documentRepository.getVaultDocumentCount();
        this.totalStorage = documentRepository.getTotalStorageUsed();

        Timber.d("DocumentViewModel initialized");
    }

    /**
     * Get all documents
     */
    public LiveData<List<DocumentEntity>> getAllDocuments() {
        return allDocuments;
    }

    /**
     * Get favorite documents
     */
    public LiveData<List<DocumentEntity>> getFavoriteDocuments() {
        return favoriteDocuments;
    }

    /**
     * Get recently viewed documents
     */
    public LiveData<List<DocumentEntity>> getRecentDocuments() {
        return recentDocuments;
    }

    /**
     * Get document count
     */
    public LiveData<Integer> getDocumentCount() {
        return documentCount;
    }

    /**
     * Get vault document count
     */
    public LiveData<Integer> getVaultCount() {
        return vaultCount;
    }

    /**
     * Get total storage used
     */
    public LiveData<Long> getTotalStorage() {
        return totalStorage;
    }

    /**
     * Search documents
     */
    public void searchDocuments(String query) {
        searchQuery.setValue(query);

        if (query == null || query.trim().isEmpty()) {
            searchResults.setValue(null);
            return;
        }

        isLoading.setValue(true);

        // Use advanced search
        documentRepository.advancedSearch(query, 50).observeForever(results -> {
            searchResults.setValue(results);
            isLoading.setValue(false);
        });
    }

    /**
     * Get search results
     */
    public LiveData<List<DocumentEntity>> getSearchResults() {
        return searchResults;
    }

    /**
     * Toggle favorite status
     */
    public void toggleFavorite(long documentId) {
        try {
            documentRepository.toggleFavorite(documentId);
            Timber.d("Favorite toggled for document: %d", documentId);
        } catch (Exception e) {
            Timber.e(e, "Failed to toggle favorite");
            errorMessage.setValue("Failed to update document");
        }
    }

    /**
     * Move document to vault
     */
    public void moveToVault(long documentId) {
        try {
            documentRepository.moveToVault(documentId);
            Timber.d("Document moved to vault: %d", documentId);
        } catch (Exception e) {
            Timber.e(e, "Failed to move to vault");
            errorMessage.setValue("Failed to move document");
        }
    }

    /**
     * Remove document from vault
     */
    public void removeFromVault(long documentId) {
        try {
            documentRepository.removeFromVault(documentId);
            Timber.d("Document removed from vault: %d", documentId);
        } catch (Exception e) {
            Timber.e(e, "Failed to remove from vault");
            errorMessage.setValue("Failed to update document");
        }
    }

    /**
     * Delete document
     */
    public void deleteDocument(DocumentEntity document) {
        try {
            isLoading.setValue(true);
            documentRepository.deleteDocument(document);
            Timber.d("Document deleted: %s", document.name);
        } catch (Exception e) {
            Timber.e(e, "Failed to delete document");
            errorMessage.setValue("Failed to delete document");
        } finally {
            isLoading.setValue(false);
        }
    }

    /**
     * Mark document as viewed
     */
    public void markDocumentViewed(long documentId) {
        try {
            documentRepository.markDocumentViewed(documentId);
        } catch (Exception e) {
            Timber.e(e, "Failed to mark document viewed");
        }
    }

    /**
     * Get selected document
     */
    public LiveData<DocumentEntity> getSelectedDocument() {
        return selectedDocument;
    }

    /**
     * Set selected document
     */
    public void selectDocument(DocumentEntity document) {
        selectedDocument.setValue(document);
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

    /**
     * Get search query
     */
    public LiveData<String> getSearchQuery() {
        return searchQuery;
    }
}

