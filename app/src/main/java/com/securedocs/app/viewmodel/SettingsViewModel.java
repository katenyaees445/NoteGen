package com.securedocs.app.viewmodel;

import android.app.Application;
import android.content.SharedPreferences;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.securedocs.app.SecureDocsApp;
import com.securedocs.app.security.PINSecurityManager;
import com.securedocs.app.security.SecurityManager;
import com.securedocs.app.security.VaultSecurityManager;
import com.securedocs.app.utils.Constants;

import timber.log.Timber;

/**
 * SettingsViewModel - ViewModel for app settings
 */
public class SettingsViewModel extends AndroidViewModel {

    private final SecurityManager securityManager;
    private final PINSecurityManager pinSecurityManager;
    private final VaultSecurityManager vaultSecurityManager;

    private final MutableLiveData<Boolean> isPINEnabled = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isVaultLockEnabled = new MutableLiveData<>();
    private final MutableLiveData<Long> autoLockTimeout = new MutableLiveData<>();
    private final MutableLiveData<Integer> themeMode = new MutableLiveData<>();

    private final MutableLiveData<String> successMessage = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public SettingsViewModel(@NonNull Application application) {
        super(application);

        // Correctly get components from the Application class
        SecureDocsApp app = (SecureDocsApp) application;
        SharedPreferences prefs = app.getEncryptedPreferences();
        
        this.securityManager = app.getSecurityManager();
        this.pinSecurityManager = securityManager.getPINSecurityManager();
        this.vaultSecurityManager = securityManager.getVaultSecurityManager();

        loadSettings();
        Timber.d("SettingsViewModel initialized");
    }

    private void loadSettings() {
        try {
            isPINEnabled.setValue(pinSecurityManager.isPINEnabled());
            isVaultLockEnabled.setValue(vaultSecurityManager.isVaultLockRequired());
            autoLockTimeout.setValue(vaultSecurityManager.getAutoLockTimeout());
        } catch (Exception e) {
            Timber.e(e, "Error loading settings");
            errorMessage.setValue("Failed to load settings");
        }
    }

    public void setPIN(String pin) {
        try {
            isLoading.setValue(true);
            if (pinSecurityManager.setPIN(pin)) {
                isPINEnabled.setValue(true);
                successMessage.setValue("PIN set successfully");
            } else {
                errorMessage.setValue("Invalid PIN format (4-8 digits)");
            }
        } catch (Exception e) {
            Timber.e(e, "Error setting PIN");
            errorMessage.setValue("Failed to set PIN");
        } finally {
            isLoading.setValue(false);
        }
    }

    public void changePIN(String currentPIN, String newPIN) {
        try {
            isLoading.setValue(true);
            if (pinSecurityManager.changePIN(currentPIN, newPIN)) {
                successMessage.setValue("PIN changed successfully");
            } else {
                errorMessage.setValue("Current PIN is incorrect");
            }
        } catch (Exception e) {
            Timber.e(e, "Error changing PIN");
            errorMessage.setValue("Failed to change PIN");
        } finally {
            isLoading.setValue(false);
        }
    }

    public void clearPIN(String currentPIN) {
        try {
            isLoading.setValue(true);
            if (pinSecurityManager.clearPIN(currentPIN)) {
                isPINEnabled.setValue(false);
                successMessage.setValue("PIN cleared");
            } else {
                errorMessage.setValue("PIN verification failed");
            }
        } catch (Exception e) {
            Timber.e(e, "Error clearing PIN");
            errorMessage.setValue("Failed to clear PIN");
        } finally {
            isLoading.setValue(false);
        }
    }

    public void enableVaultSecurity(boolean usePIN) {
        try {
            vaultSecurityManager.enableVaultSecurity(usePIN);
            isVaultLockEnabled.setValue(true);
            successMessage.setValue("Vault security enabled");
        } catch (Exception e) {
            Timber.e(e, "Error enabling vault security");
            errorMessage.setValue("Failed to enable vault security");
        }
    }

    public void disableVaultSecurity() {
        try {
            vaultSecurityManager.disableVaultSecurity();
            isVaultLockEnabled.setValue(false);
            successMessage.setValue("Vault security disabled");
        } catch (Exception e) {
            Timber.e(e, "Error disabling vault security");
            errorMessage.setValue("Failed to disable vault security");
        }
    }

    public void setAutoLockTimeout(long timeout) {
        try {
            vaultSecurityManager.setAutoLockTimeout(timeout);
            autoLockTimeout.setValue(timeout);
            successMessage.setValue("Auto-lock timeout updated");
        } catch (Exception e) {
            Timber.e(e, "Error setting auto-lock timeout");
            errorMessage.setValue("Failed to set timeout");
        }
    }

    public void setThemeMode(int mode) {
        try {
            themeMode.setValue(mode);
            successMessage.setValue("Theme updated");
        } catch (Exception e) {
            Timber.e(e, "Error setting theme");
            errorMessage.setValue("Failed to set theme");
        }
    }

    public MutableLiveData<Boolean> getIsPINEnabled() { return isPINEnabled; }
    public MutableLiveData<Boolean> getIsVaultLockEnabled() { return isVaultLockEnabled; }
    public MutableLiveData<Long> getAutoLockTimeout() { return autoLockTimeout; }
    public MutableLiveData<Integer> getThemeMode() { return themeMode; }
    public MutableLiveData<String> getSuccessMessage() { return successMessage; }
    public void clearSuccess() { successMessage.setValue(null); }
    public MutableLiveData<String> getErrorMessage() { return errorMessage; }
    public void clearError() { errorMessage.setValue(null); }
    public MutableLiveData<Boolean> getIsLoading() { return isLoading; }
}
