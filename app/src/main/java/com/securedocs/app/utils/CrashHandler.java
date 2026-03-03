package com.securedocs.app.utils;

import android.content.Context;
import android.content.Intent;

import com.securedocs.app.SecureDocsApp;

import timber.log.Timber;

/**
 * CrashHandler - Handles uncaught exceptions globally
 *
 * Features:
 * - Catches unhandled exceptions
 * - Logs crash information securely
 * - Prevents data loss
 *
 * @author SecureDocs Team
 */
public class CrashHandler implements Thread.UncaughtExceptionHandler {

    private static final String TAG = "CrashHandler";
    private Thread.UncaughtExceptionHandler defaultHandler;

    public CrashHandler() {
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
    }

    @Override
    public void uncaughtException(Thread thread, Throwable exception) {
        try {
            // Log the crash
            logCrash(thread, exception);

            // Save crash data to secure storage for later analysis
            saveCrashLog(exception);

        } catch (Exception e) {
            Timber.e(e, "Failed to handle crash");
        }

        // Call the default exception handler to let the system handle it
        if (defaultHandler != null) {
            defaultHandler.uncaughtException(thread, exception);
        } else {
            // Fallback: terminate the process
            System.exit(1);
        }
    }

    /**
     * Log crash information
     */
    private void logCrash(Thread thread, Throwable exception) {
        Timber.e(exception, "Uncaught exception in thread: %s", thread.getName());
    }

    /**
     * Save crash log to encrypted storage for debugging
     */
    private void saveCrashLog(Throwable exception) {
        try {
            // TODO: Implement encrypted crash log storage
            // This will be used for debugging and analytics
            String crashLog = getStackTrace(exception);
            Timber.d("Crash log: %s", crashLog);
        } catch (Exception e) {
            Timber.e(e, "Failed to save crash log");
        }
    }

    /**
     * Get stack trace as string
     */
    private String getStackTrace(Throwable exception) {
        StringBuilder sb = new StringBuilder();
        sb.append(exception.getClass().getName()).append(": ").append(exception.getMessage()).append("\n");
        for (StackTraceElement element : exception.getStackTrace()) {
            sb.append("\tat ").append(element).append("\n");
        }
        return sb.toString();
    }
}

