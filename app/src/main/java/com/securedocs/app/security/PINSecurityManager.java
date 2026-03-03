package com.securedocs.app.security;

import android.content.Context;
import android.content.SharedPreferences;

import com.securedocs.app.utils.FileSecurityManager;

import java.security.MessageDigest;
import java.security.SecureRandom;

import timber.log.Timber;

/**
 * PINSecurityManager - Handles PIN code authentication and management
 */
public class PINSecurityManager {

    private static final int MIN_PIN_LENGTH = 4;
    private static final int MAX_PIN_LENGTH = 8;
    private static final int SALT_LENGTH = 16;
    private static final String PREF_PIN_HASH = "pin_hash";
    private static final String PREF_PIN_SALT = "pin_salt";
    private static final String PREF_PIN_ENABLED = "pin_enabled";
    private static final String PREF_FAILED_ATTEMPTS = "failed_attempts";

    private Context context;
    private SharedPreferences preferences;
    private FileSecurityManager fileSecurityManager;

    public PINSecurityManager(Context context, SharedPreferences preferences,
                              FileSecurityManager fileSecurityManager) {
        this.context = context.getApplicationContext();
        this.preferences = preferences;
        this.fileSecurityManager = fileSecurityManager;
    }

    public boolean setPIN(String pin) {
        try {
            if (!isValidPINFormat(pin)) {
                Timber.w("Invalid PIN format");
                return false;
            }

            byte[] salt = generateSalt();
            byte[] pinHash = hashPIN(pin, salt);

            preferences.edit()
                    .putString(PREF_PIN_HASH, bytesToHex(pinHash))
                    .putString(PREF_PIN_SALT, bytesToHex(salt))
                    .putBoolean(PREF_PIN_ENABLED, true)
                    .putInt(PREF_FAILED_ATTEMPTS, 0)
                    .apply();

            Timber.d("PIN set successfully");
            return true;

        } catch (Exception e) {
            Timber.e(e, "Failed to set PIN");
            return false;
        }
    }

    public boolean verifyPIN(String pin) {
        try {
            String storedHash = preferences.getString(PREF_PIN_HASH, "");
            String storedSalt = preferences.getString(PREF_PIN_SALT, "");

            if (storedHash.isEmpty() || storedSalt.isEmpty()) {
                Timber.w("No PIN set");
                return false;
            }

            byte[] salt = hexToBytes(storedSalt);
            byte[] computedHash = hashPIN(pin, salt);
            byte[] storedHashBytes = hexToBytes(storedHash);

            boolean isMatch = constantTimeEquals(computedHash, storedHashBytes);

            if (!isMatch) {
                incrementFailedAttempts();
                Timber.w("PIN verification failed");
            } else {
                resetFailedAttempts();
                Timber.d("PIN verified successfully");
            }

            return isMatch;

        } catch (Exception e) {
            Timber.e(e, "PIN verification error");
            return false;
        }
    }

    public boolean changePIN(String currentPIN, String newPIN) {
        if (!verifyPIN(currentPIN)) {
            Timber.w("Current PIN is incorrect");
            return false;
        }
        return setPIN(newPIN);
    }

    public boolean clearPIN(String currentPIN) {
        if (!verifyPIN(currentPIN)) {
            Timber.w("Current PIN is incorrect");
            return false;
        }

        preferences.edit()
                .remove(PREF_PIN_HASH)
                .remove(PREF_PIN_SALT)
                .putBoolean(PREF_PIN_ENABLED, false)
                .putInt(PREF_FAILED_ATTEMPTS, 0)
                .apply();

        Timber.d("PIN cleared successfully");
        return true;
    }

    public boolean isPINEnabled() {
        return preferences.getBoolean(PREF_PIN_ENABLED, false);
    }

    public int getFailedAttempts() {
        return preferences.getInt(PREF_FAILED_ATTEMPTS, 0);
    }

    private void incrementFailedAttempts() {
        int attempts = getFailedAttempts();
        preferences.edit()
                .putInt(PREF_FAILED_ATTEMPTS, attempts + 1)
                .apply();
    }

    private void resetFailedAttempts() {
        preferences.edit()
                .putInt(PREF_FAILED_ATTEMPTS, 0)
                .apply();
    }

    private boolean isValidPINFormat(String pin) {
        if (pin == null || pin.isEmpty()) return false;
        return pin.matches("^[0-9]+$") && pin.length() >= MIN_PIN_LENGTH && pin.length() <= MAX_PIN_LENGTH;
    }

    private byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private byte[] hashPIN(String pin, byte[] salt) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        digest.update(salt);
        return digest.digest(pin.getBytes());
    }

    private boolean constantTimeEquals(byte[] a, byte[] b) {
        if (a.length != b.length) return false;
        int result = 0;
        for (int i = 0; i < a.length; i++) {
            result |= a[i] ^ b[i];
        }
        return result == 0;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private byte[] hexToBytes(String hex) {
        int len = hex.length();
        byte[] bytes = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            bytes[i / 2] = (byte) ((Character.digit(hex.charAt(i), 16) << 4)
                    + Character.digit(hex.charAt(i + 1), 16));
        }
        return bytes;
    }

    public boolean isPINLocked() {
        return getFailedAttempts() >= 5;
    }

    public void unlockPIN() {
        resetFailedAttempts();
    }
}
