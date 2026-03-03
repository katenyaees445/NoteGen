package com.securedocs.app.security;

import android.app.Activity;
import android.view.WindowManager;

import timber.log.Timber;

/**
 * ScreenSecurityManager - Prevents screenshots and screen recording on sensitive screens
 *
 * Features:
 * - Prevent screenshots
 * - Prevent screen recording
 * - Protect sensitive activities
 * - Content blanking on app background
 *
 * @author SecureDocs Team
 */
public class ScreenSecurityManager {

    private static final String TAG = "ScreenSecurityManager";

    /**
     * Enable screenshot prevention for an activity
     *
     * @param activity Activity to protect
     */
    public static void preventScreenshots(Activity activity) {
        try {
            activity.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
            Timber.d("Screenshots prevented for activity: %s", activity.getClass().getSimpleName());
        } catch (Exception e) {
            Timber.e(e, "Failed to prevent screenshots");
        }
    }

    /**
     * Allow screenshots for an activity
     *
     * @param activity Activity to allow screenshots
     */
    public static void allowScreenshots(Activity activity) {
        try {
            activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            Timber.d("Screenshots allowed for activity: %s", activity.getClass().getSimpleName());
        } catch (Exception e) {
            Timber.e(e, "Failed to allow screenshots");
        }
    }

    /**
     * Check if screenshots are prevented
     */
    public static boolean isScreenshotPrevented(Activity activity) {
        try {
            return (activity.getWindow().getAttributes().flags &
                   WindowManager.LayoutParams.FLAG_SECURE) != 0;
        } catch (Exception e) {
            Timber.e(e, "Error checking screenshot prevention");
            return false;
        }
    }

    /**
     * Protect sensitive UI elements from being captured
     * Note: This is a foundation - actual implementation requires view-level protections
     */
    public static void protectSensitiveUI(Activity activity) {
        try {
            // Prevent screenshots
            preventScreenshots(activity);

            // Additional security measures can be added:
            // - Disable copy/paste for sensitive fields
            // - Blur overlays in screenshots
            // - Custom keyboard for passwords

            Timber.d("Sensitive UI protected for: %s", activity.getClass().getSimpleName());
        } catch (Exception e) {
            Timber.e(e, "Failed to protect sensitive UI");
        }
    }
}

