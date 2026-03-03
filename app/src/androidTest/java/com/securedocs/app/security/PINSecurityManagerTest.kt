package com.securedocs.app.security;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;
import androidx.test.core.app.ApplicationProvider;

import com.securedocs.app.utils.FileSecurityManager;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * PINSecurityManagerTest - Unit tests for PIN management
 *
 * @author SecureDocs Team
 */
public class PINSecurityManagerTest {

    private PINSecurityManager pinSecurityManager;
    private EncryptedSharedPreferences preferences;
    private FileSecurityManager fileSecurityManager;

    @Before
    public void setUp() throws Exception {
        MasterKey masterKey = new MasterKey.Builder(ApplicationProvider.getApplicationContext())
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build();

        preferences = EncryptedSharedPreferences.create(
                ApplicationProvider.getApplicationContext(),
                "test_prefs",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        );

        fileSecurityManager = new FileSecurityManager(ApplicationProvider.getApplicationContext());
        pinSecurityManager = new PINSecurityManager(
                ApplicationProvider.getApplicationContext(),
                preferences,
                fileSecurityManager
        );
    }

    @Test
    public void testSetPIN() {
        boolean result = pinSecurityManager.setPIN("1234");
        assertTrue("PIN should be set successfully", result);
        assertTrue("PIN should be enabled", pinSecurityManager.isPINEnabled());
    }

    @Test
    public void testSetInvalidPIN() {
        // Too short
        assertFalse("PIN too short should fail", pinSecurityManager.setPIN("12"));

        // Non-numeric
        assertFalse("Non-numeric PIN should fail", pinSecurityManager.setPIN("abcd"));

        // Too long
        assertFalse("PIN too long should fail", pinSecurityManager.setPIN("123456789"));

        // Empty
        assertFalse("Empty PIN should fail", pinSecurityManager.setPIN(""));
    }

    @Test
    public void testVerifyPIN() {
        // Set PIN
        pinSecurityManager.setPIN("1234");

        // Verify correct PIN
        assertTrue("Correct PIN should verify", pinSecurityManager.verifyPIN("1234"));

        // Verify incorrect PIN
        assertFalse("Incorrect PIN should fail", pinSecurityManager.verifyPIN("5678"));
    }

    @Test
    public void testChangePIN() {
        // Set initial PIN
        pinSecurityManager.setPIN("1234");

        // Change PIN with correct current PIN
        assertTrue("PIN should change with correct current PIN",
                   pinSecurityManager.changePIN("1234", "5678"));

        // Verify new PIN works
        assertTrue("New PIN should verify", pinSecurityManager.verifyPIN("5678"));

        // Old PIN should not work
        assertFalse("Old PIN should not work", pinSecurityManager.verifyPIN("1234"));
    }

    @Test
    public void testChangePINWithWrongCurrent() {
        // Set initial PIN
        pinSecurityManager.setPIN("1234");

        // Try to change with wrong current PIN
        assertFalse("PIN change should fail with wrong current PIN",
                    pinSecurityManager.changePIN("9999", "5678"));
    }

    @Test
    public void testClearPIN() {
        // Set PIN
        pinSecurityManager.setPIN("1234");
        assertTrue("PIN should be enabled", pinSecurityManager.isPINEnabled());

        // Clear PIN
        assertTrue("PIN should clear with correct PIN", pinSecurityManager.clearPIN("1234"));
        assertFalse("PIN should be disabled", pinSecurityManager.isPINEnabled());
    }

    @Test
    public void testClearPINWithWrongPIN() {
        // Set PIN
        pinSecurityManager.setPIN("1234");

        // Try to clear with wrong PIN
        assertFalse("PIN clear should fail with wrong PIN", pinSecurityManager.clearPIN("9999"));
        assertTrue("PIN should still be enabled", pinSecurityManager.isPINEnabled());
    }

    @Test
    public void testFailedAttempts() {
        // Set PIN
        pinSecurityManager.setPIN("1234");
        assertEquals("Failed attempts should be 0", 0, pinSecurityManager.getFailedAttempts());

        // Wrong PIN increases attempts
        pinSecurityManager.verifyPIN("5678");
        assertEquals("Failed attempts should be 1", 1, pinSecurityManager.getFailedAttempts());

        // Multiple wrong attempts
        pinSecurityManager.verifyPIN("5678");
        pinSecurityManager.verifyPIN("5678");
        assertEquals("Failed attempts should be 3", 3, pinSecurityManager.getFailedAttempts());

        // Correct PIN resets attempts
        pinSecurityManager.verifyPIN("1234");
        assertEquals("Failed attempts should be 0 after correct PIN", 0, pinSecurityManager.getFailedAttempts());
    }

    @Test
    public void testPINLocking() {
        // Set PIN
        pinSecurityManager.setPIN("1234");

        // Simulate 5 failed attempts
        for (int i = 0; i < 5; i++) {
            pinSecurityManager.verifyPIN("9999");
        }

        assertTrue("PIN should be locked after 5 failed attempts", pinSecurityManager.isPINLocked());

        // Unlock
        pinSecurityManager.unlockPIN();
        assertFalse("PIN should be unlocked", pinSecurityManager.isPINLocked());
    }
}

