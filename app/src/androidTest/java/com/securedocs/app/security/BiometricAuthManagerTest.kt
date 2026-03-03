package com.securedocs.app.security;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * BiometricAuthManagerTest - Unit tests for biometric authentication
 *
 * @author SecureDocs Team
 */
@RunWith(AndroidJUnit4.class)
public class BiometricAuthManagerTest {

    private BiometricAuthManager biometricAuthManager;
    private Context context;

    @Before
    public void setUp() {
        context = ApplicationProvider.getApplicationContext();
        biometricAuthManager = new BiometricAuthManager(context);
    }

    @Test
    public void testBiometricAvailabilityCheck() {
        // This test checks if we can detect biometric availability
        // It won't fail on devices without biometric hardware
        assertNotNull(biometricAuthManager);

        // Just ensure no exception is thrown
        try {
            boolean available = biometricAuthManager.isBiometricAvailable();
            assertFalse("Biometric should not be available in test environment", available);
        } catch (Exception e) {
            fail("Biometric availability check should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testFingerPrintAvailabilityCheck() {
        try {
            boolean available = biometricAuthManager.isFingerPrintAvailable();
            assertFalse("Fingerprint should not be available in test environment", available);
        } catch (Exception e) {
            fail("Fingerprint availability check should not throw exception: " + e.getMessage());
        }
    }

    @Test
    public void testAuthenticationInitiation() {
        // Test that authentication can be initiated without crashing
        assertNotNull(biometricAuthManager);

        try {
            biometricAuthManager.authenticate(new BiometricAuthManager.BiometricAuthCallback() {
                @Override
                public void onAuthenticationSuccess() {
                }

                @Override
                public void onAuthenticationFailed() {
                }

                @Override
                public void onAuthenticationError(Exception error) {
                }

                @Override
                public void onAuthenticationStarted() {
                }

                @Override
                public void onBiometricNotAvailable() {
                }
            });
        } catch (Exception e) {
            fail("Authentication initiation should not throw exception: " + e.getMessage());
        }
    }
}

