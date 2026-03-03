package com.securedocs.app.security;

import android.content.Context;
import android.content.SharedPreferences;

import com.securedocs.app.utils.FileSecurityManager;

import timber.log.Timber;

/**
 * SecurityManager - Facade for all security operations
 */
public class SecurityManager {

    private static volatile SecurityManager INSTANCE;

    private PINSecurityManager pinSecurityManager;
    private VaultSecurityManager vaultSecurityManager;
    private ScreenSecurityManager screenSecurityManager;
    private FileSecurityManager fileSecurityManager;
    private Context context;

    private SecurityManager(Context context, SharedPreferences preferences,
                           FileSecurityManager fileSecurityManager) {
        this.context = context.getApplicationContext();
        this.fileSecurityManager = fileSecurityManager;

        this.pinSecurityManager = new PINSecurityManager(context, preferences, fileSecurityManager);
        this.vaultSecurityManager = new VaultSecurityManager(context, preferences);

        Timber.d("SecurityManager initialized");
    }

    public static SecurityManager getInstance(Context context, SharedPreferences preferences,
                                             FileSecurityManager fileSecurityManager) {
        if (INSTANCE == null) {
            synchronized (SecurityManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new SecurityManager(context, preferences, fileSecurityManager);
                }
            }
        }
        return INSTANCE;
    }

    public PINSecurityManager getPINSecurityManager() {
        return pinSecurityManager;
    }

    public VaultSecurityManager getVaultSecurityManager() {
        return vaultSecurityManager;
    }

    public ScreenSecurityManager getScreenSecurityManager() {
        return screenSecurityManager;
    }

    public FileSecurityManager getFileSecurityManager() {
        return fileSecurityManager;
    }

    public void authenticate(AuthenticationMethod method, AuthCallback callback) {
        try {
            switch (method) {
                case PIN:
                    if (pinSecurityManager.isPINEnabled()) {
                        if (callback != null) {
                            callback.onAuthenticationRequired(AuthenticationMethod.PIN);
                        }
                    } else {
                        if (callback != null) {
                            callback.onAuthenticationError(new Exception("PIN not enabled"));
                        }
                    }
                    break;
                default:
                    if (callback != null) {
                        callback.onAuthenticationSuccess();
                    }
            }
        } catch (Exception e) {
            Timber.e(e, "Authentication error");
            if (callback != null) {
                callback.onAuthenticationError(e);
            }
        }
    }

    public boolean isAuthenticationRequired() {
        return pinSecurityManager.isPINEnabled() ||
               vaultSecurityManager.isVaultLockRequired();
    }

    public AuthenticationMethod getPrimaryAuthMethod() {
        if (pinSecurityManager.isPINEnabled()) {
            return AuthenticationMethod.PIN;
        } else {
            return AuthenticationMethod.NONE;
        }
    }

    public enum AuthenticationMethod {
        NONE,
        PIN
    }

    public interface AuthCallback {
        void onAuthenticationSuccess();
        void onAuthenticationFailed();
        void onAuthenticationError(Exception error);
        void onAuthenticationStarted();
        void onAuthenticationRequired(AuthenticationMethod method);
    }
}
