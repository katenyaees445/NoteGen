package com.securedocs.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.securedocs.app.data.model.DocumentEntity;
import com.securedocs.app.data.repository.DocumentRepository;
import com.securedocs.app.security.SecurityManager;
import com.securedocs.app.security.VaultSecurityManager;
import com.securedocs.app.utils.FileSecurityManager;

import java.util.List;

import timber.log.Timber;

/**
 * VaultViewModel - ViewModel for vault management
 *
 * Responsibilities:
 * - Vault document management
 * - Vault lock/unlock
 * - Authentication
 * - Auto-lock management
 *
 * @author SecureDocs Team
 */
public class VaultViewModel extends AndroidViewModel {

    private final DocumentRepository documentRepository;
    private final SecurityManager securityManager;
    private final VaultSecurityManager vaultSecurityManager;

    // LiveData
    private final LiveData<List<DocumentEntity>> vaultDocuments;
    private final LiveData<Integer> vaultDocumentCount;

    // Vault state
    private final MutableLiveData<Boolean> isVaultLocked = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isAuthenticated = new MutableLiveData<>(false);
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    // Auto-lock timer
    private final MutableLiveData<Long> timeUntilAutoLock = new MutableLiveData<>();

    public VaultViewModel(@NonNull Application application) {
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
        this.vaultSecurityManager = securityManager.getVaultSecurityManager();

        // Initialize LiveData
        this.vaultDocuments = documentRepository.getVaultDocuments();
        this.vaultDocumentCount = documentRepository.getVaultDocumentCount();

        // Initialize vault state
        updateVaultLockStatus();

        Timber.d("VaultViewModel initialized");
    }

    /**
     * Get vault documents
     */
    public LiveData<List<DocumentEntity>> getVaultDocuments() {
        return vaultDocuments;
    }

    /**
     * Get vault document count
     */
    public LiveData<Integer> getVaultDocumentCount() {
        return vaultDocumentCount;
    }

    /**
     * Get vault lock status
     */
    public LiveData<Boolean> getIsVaultLocked() {
        return isVaultLocked;
    }

    /**
     * Get authentication status
     */
    public LiveData<Boolean> getIsAuthenticated() {
        return isAuthenticated;
    }

    /**
     * Authenticate with biometric or PIN
     */
    public void authenticateVault(SecurityManager.AuthenticationMethod method) {
        isLoading.setValue(true);

        securityManager.authenticate(method, new SecurityManager.AuthCallback() {
            @Override
            public void onAuthenticationSuccess() {
                unlockVault();
                isAuthenticated.setValue(true);
                isLoading.setValue(false);
                Timber.d("Vault authenticated successfully");
            }

            @Override
            public void onAuthenticationFailed() {
                isLoading.setValue(false);
                errorMessage.setValue("Authentication failed");
                Timber.w("Vault authentication failed");
            }

            @Override
            public void onAuthenticationError(Exception error) {
                isLoading.setValue(false);
                errorMessage.setValue(error.getMessage());
                Timber.e(error, "Vault authentication error");
            }

            @Override
            public void onAuthenticationStarted() {
                isLoading.setValue(true);
                Timber.d("Vault authentication started");
            }

            @Override
            public void onAuthenticationRequired(SecurityManager.AuthenticationMethod requiredMethod) {
                isLoading.setValue(false);
                errorMessage.setValue("Authentication required: " + requiredMethod);
                Timber.d("Authentication required: %s", requiredMethod);
            }
        });
    }

    /**
     * Lock vault
     */
    public void lockVault() {
        try {
            vaultSecurityManager.lockVault();
            isVaultLocked.setValue(true);
            isAuthenticated.setValue(false);
            Timber.d("Vault locked");
        } catch (Exception e) {
            Timber.e(e, "Failed to lock vault");
            errorMessage.setValue("Failed to lock vault");
        }
    }

    /**
     * Unlock vault
     */
    private void unlockVault() {
        try {
            vaultSecurityManager.unlockVault();
            isVaultLocked.setValue(false);
            updateAutoLockTimer();
            Timber.d("Vault unlocked");
        } catch (Exception e) {
            Timber.e(e, "Failed to unlock vault");
            errorMessage.setValue("Failed to unlock vault");
        }
    }

    /**
     * Check if vault needs auto-lock
     */
    public void checkAutoLock() {
        try {
            if (vaultSecurityManager.shouldAutoLockVault()) {
                lockVault();
                Timber.d("Vault auto-locked");
            } else {
                updateAutoLockTimer();
            }
        } catch (Exception e) {
            Timber.e(e, "Error checking auto-lock");
        }
    }

    /**
     * Update auto-lock timer
     */
    private void updateAutoLockTimer() {
        try {
            long timeRemaining = vaultSecurityManager.getTimeUntilAutoLock();
            timeUntilAutoLock.setValue(timeRemaining);
            Timber.d("Time until auto-lock: %d ms", timeRemaining);
        } catch (Exception e) {
            Timber.e(e, "Error updating auto-lock timer");
        }
    }

    /**
     * Update vault lock status
     */
    private void updateVaultLockStatus() {
        try {
            boolean locked = vaultSecurityManager.isVaultLocked();
            isVaultLocked.setValue(locked);
        } catch (Exception e) {
            Timber.e(e, "Error updating vault status");
        }
    }

    /**
     * Get time until auto-lock
     */
    public LiveData<Long> getTimeUntilAutoLock() {
        return timeUntilAutoLock;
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
            errorMessage.setValue("Failed to remove document");
        }
    }

    /**
     * Delete document from vault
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

