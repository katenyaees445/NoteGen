package com.securedocs.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.securedocs.app.R;

import timber.log.Timber;

/**
 * SplashActivity - Splash screen shown at app startup
 *
 * Features:
 * - Branding display
 * - Security initialization
 * - First launch detection
 * - Smooth transitions
 *
 * @author SecureDocs Team
 */
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        Timber.d("SplashActivity created");

        // Start main activity after delay
        startMainActivityWithDelay();
    }

    /**
     * Start main activity with delay
     */
    private void startMainActivityWithDelay() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            try {
                // Check if first launch
                boolean isFirstLaunch = checkFirstLaunch();

                Intent intent;
                if (isFirstLaunch) {
                    // Go to onboarding
                    intent = new Intent(SplashActivity.this, OnboardingActivity.class);
                } else {
                    // Go to main activity
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                }

                startActivity(intent);
                finish();

                // Apply transition animation
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);

            } catch (Exception e) {
                Timber.e(e, "Error starting next activity");
                // Fallback to main activity
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }
        }, SPLASH_DURATION);
    }

    /**
     * Check if this is first launch
     */
    private boolean checkFirstLaunch() {
        try {
            // TODO: Check shared preferences for first launch flag
            return false; // For now, assume not first launch
        } catch (Exception e) {
            Timber.e(e, "Error checking first launch");
            return false;
        }
    }

    @Override
    public void onBackPressed() {
        // Don't allow back press on splash screen
    }
}

