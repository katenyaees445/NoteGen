package com.securedocs.app;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

import com.securedocs.app.security.SecurityManager;
import com.securedocs.app.utils.CrashHandler;
import com.securedocs.app.utils.FileSecurityManager;

import timber.log.Timber;

/**
 * SecureDocsApp - Application class for SecureDocs Pro
 */
public class SecureDocsApp extends Application {

    private static SecureDocsApp instance;
    private SharedPreferences encryptedPreferences;
    private FileSecurityManager fileSecurityManager;
    private SecurityManager securityManager;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        initializeLogging();
        initializeSecurity();
        setupCrashHandler();

        Timber.d("SecureDocsApp initialized successfully");
    }

    private void initializeLogging() {
        if (com.securedocs.app.BuildConfig.DEBUG) {
            Timber.plant(new Timber.DebugTree());
        } else {
            Timber.plant(new ReleaseTree());
        }
    }

    private void initializeSecurity() {
        try {
            initializeEncryptedPreferences();
            this.fileSecurityManager = new FileSecurityManager(this);
            this.securityManager = SecurityManager.getInstance(this, encryptedPreferences, fileSecurityManager);
        } catch (Exception e) {
            Timber.e(e, "Failed to initialize security components");
        }
    }

    private void initializeEncryptedPreferences() {
        try {
            MasterKey masterKey = new MasterKey.Builder(this)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            this.encryptedPreferences = EncryptedSharedPreferences.create(
                    this,
                    "securedocs_encrypted_prefs",
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Timber.e(e, "Failed to initialize encrypted preferences");
        }
    }

    private void setupCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler(new CrashHandler());
    }

    public static SecureDocsApp getInstance() {
        return instance;
    }

    public SharedPreferences getEncryptedPreferences() {
        return encryptedPreferences;
    }

    @SuppressWarnings("unused")
    public FileSecurityManager getFileSecurityManager() {
        return fileSecurityManager;
    }

    public SecurityManager getSecurityManager() {
        return securityManager;
    }

    private static class ReleaseTree extends Timber.Tree {
        @Override
        @SuppressLint("LogNotTimber")
        protected void log(int priority, @Nullable String tag, @NonNull String message, @Nullable Throwable t) {
            if (priority == Log.ERROR || priority == Log.WARN) {
                String logTag = tag != null ? tag : "SecureDocs";
                if (t != null) {
                    Log.e(logTag, message, t);
                } else {
                    Log.println(priority, logTag, message);
                }
            }
        }
    }
}
