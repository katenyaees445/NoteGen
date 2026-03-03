package com.securedocs.app.security;

import android.content.Context;
import android.content.SharedPreferences;

import com.securedocs.app.utils.Constants;

import timber.log.Timber;

/**
 * VaultSecurityManager - Manages vault-specific security
 */
public class VaultSecurityManager {

    private static final String PREF_VAULT_LOCKED = "vault_locked";
    private static final String PREF_LAST_VAULT_ACCESS = "last_vault_access";
    private static final String PREF_AUTO_LOCK_TIMEOUT = "auto_lock_timeout";
    private static final String PREF_VAULT_LOCK_REQUIRED = "vault_lock_required";

    private Context context;
    private SharedPreferences preferences;

    public VaultSecurityManager(Context context, SharedPreferences preferences) {
        this.context = context.getApplicationContext();
        this.preferences = preferences;
    }

    public void lockVault() {
        try {
            preferences.edit()
                    .putBoolean(PREF_VAULT_LOCKED, true)
                    .apply();
            Timber.d("Vault locked");
        } catch (Exception e) {
            Timber.e(e, "Failed to lock vault");
        }
    }

    public void unlockVault() {
        try {
            preferences.edit()
                    .putBoolean(PREF_VAULT_LOCKED, false)
                    .putLong(PREF_LAST_VAULT_ACCESS, System.currentTimeMillis())
                    .apply();
            Timber.d("Vault unlocked");
        } catch (Exception e) {
            Timber.e(e, "Failed to unlock vault");
        }
    }

    public boolean isVaultLocked() {
        return preferences.getBoolean(PREF_VAULT_LOCKED, true);
    }

    public void setAutoLockTimeout(long timeout) {
        try {
            preferences.edit()
                    .putLong(PREF_AUTO_LOCK_TIMEOUT, timeout)
                    .apply();
        } catch (Exception e) {
            Timber.e(e, "Failed to set auto-lock timeout");
        }
    }

    public long getAutoLockTimeout() {
        return preferences.getLong(PREF_AUTO_LOCK_TIMEOUT, 300000); // Default 5 mins
    }

    public boolean shouldAutoLockVault() {
        try {
            long timeout = getAutoLockTimeout();
            if (timeout == 0) return true; // Immediate
            if (timeout == Long.MAX_VALUE) return false; // Never

            long lastAccess = preferences.getLong(PREF_LAST_VAULT_ACCESS, System.currentTimeMillis());
            long timeSinceAccess = System.currentTimeMillis() - lastAccess;

            return timeSinceAccess > timeout;
        } catch (Exception e) {
            Timber.e(e, "Error checking auto-lock");
            return false;
        }
    }

    public void updateLastAccessTime() {
        try {
            preferences.edit()
                    .putLong(PREF_LAST_VAULT_ACCESS, System.currentTimeMillis())
                    .apply();
        } catch (Exception e) {
            Timber.e(e, "Failed to update last access time");
        }
    }

    public void setVaultLockRequired(boolean required) {
        try {
            preferences.edit()
                    .putBoolean(PREF_VAULT_LOCK_REQUIRED, required)
                    .apply();
        } catch (Exception e) {
            Timber.e(e, "Failed to set vault lock requirement");
        }
    }

    public boolean isVaultLockRequired() {
        return preferences.getBoolean(PREF_VAULT_LOCK_REQUIRED, false);
    }

    public void enableVaultSecurity(boolean usePIN) {
        try {
            preferences.edit()
                    .putBoolean(PREF_VAULT_LOCK_REQUIRED, true)
                    .apply();
        } catch (Exception e) {
            Timber.e(e, "Failed to enable vault security");
        }
    }

    public void disableVaultSecurity() {
        try {
            preferences.edit()
                    .putBoolean(PREF_VAULT_LOCK_REQUIRED, false)
                    .apply();
            unlockVault();
        } catch (Exception e) {
            Timber.e(e, "Failed to disable vault security");
        }
    }
}
