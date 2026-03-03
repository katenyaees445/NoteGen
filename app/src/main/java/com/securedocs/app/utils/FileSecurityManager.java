package com.securedocs.app.utils;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.IvParameterSpec;

import timber.log.Timber;

/**
 * FileSecurityManager - Handles AES-256 encryption/decryption of files
 *
 * Features:
 * - AES-256 encryption using Android Keystore
 * - Secure key generation and storage
 * - File encryption and decryption
 * - IV (Initialization Vector) handling
 *
 * @author SecureDocs Team
 */
public class FileSecurityManager {

    private static final String TAG = "FileSecurityManager";
    private static final String KEY_ALIAS = "securedocs_master_key";
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String ENCRYPTION_ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final String KEY_ALGORITHM = KeyProperties.KEY_ALGORITHM_AES;
    private static final int KEY_SIZE = 256;

    private Context context;
    private SecretKey encryptionKey;

    public FileSecurityManager(Context context) {
        this.context = context;
        initializeEncryptionKey();
    }

    /**
     * Initialize or retrieve the master encryption key from Android Keystore
     */
    private void initializeEncryptionKey() {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);

            // Check if key already exists
            if (keyStore.containsAlias(KEY_ALIAS)) {
                encryptionKey = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
                Timber.d("Using existing encryption key");
            } else {
                // Generate new key
                generateNewKey();
                Timber.d("Generated new encryption key");
            }
        } catch (Exception e) {
            Timber.e(e, "Failed to initialize encryption key");
        }
    }

    /**
     * Generate a new AES-256 key using Android Keystore
     */
    private void generateNewKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance(KEY_ALGORITHM, KEYSTORE_PROVIDER);

            KeyGenParameterSpec keySpec = new KeyGenParameterSpec.Builder(
                    KEY_ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(KEY_SIZE)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
                    .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
                    .setUserAuthenticationRequired(false) // Can be enabled for biometric protection
                    .build();

            keyGenerator.init(keySpec);
            encryptionKey = keyGenerator.generateKey();
        } catch (Exception e) {
            Timber.e(e, "Failed to generate encryption key");
        }
    }

    /**
     * Encrypt file content using AES-256
     *
     * @param inputFile Original file to encrypt
     * @param outputFile Encrypted output file
     * @return true if encryption successful
     */
    public boolean encryptFile(File inputFile, File outputFile) {
        try {
            if (encryptionKey == null) {
                Timber.e("Encryption key not initialized");
                return false;
            }

            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey);

            // Get IV for CBC mode
            byte[] iv = cipher.getIV();

            // Read input file
            byte[] inputData = readFileBytes(inputFile);
            if (inputData == null) {
                return false;
            }

            // Encrypt data
            byte[] encryptedData = cipher.doFinal(inputData);

            // Write IV + encrypted data to output file
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                // Write IV length (4 bytes)
                fos.write((iv.length >> 24) & 0xFF);
                fos.write((iv.length >> 16) & 0xFF);
                fos.write((iv.length >> 8) & 0xFF);
                fos.write(iv.length & 0xFF);

                // Write IV
                fos.write(iv);

                // Write encrypted data
                fos.write(encryptedData);
            }

            Timber.d("File encrypted successfully: %s", outputFile.getName());
            return true;

        } catch (Exception e) {
            Timber.e(e, "File encryption failed");
            return false;
        }
    }

    /**
     * Decrypt file content using AES-256
     *
     * @param encryptedFile Encrypted input file
     * @param outputFile Decrypted output file
     * @return true if decryption successful
     */
    public boolean decryptFile(File encryptedFile, File outputFile) {
        try {
            if (encryptionKey == null) {
                Timber.e("Encryption key not initialized");
                return false;
            }

            // Read encrypted file
            byte[] encryptedData = readFileBytes(encryptedFile);
            if (encryptedData == null || encryptedData.length < 4) {
                Timber.e("Invalid encrypted file format");
                return false;
            }

            // Extract IV length
            int ivLength = ((encryptedData[0] & 0xFF) << 24) |
                          ((encryptedData[1] & 0xFF) << 16) |
                          ((encryptedData[2] & 0xFF) << 8) |
                          (encryptedData[3] & 0xFF);

            if (ivLength <= 0 || ivLength > 16) {
                Timber.e("Invalid IV length: %d", ivLength);
                return false;
            }

            // Extract IV
            byte[] iv = new byte[ivLength];
            System.arraycopy(encryptedData, 4, iv, 0, ivLength);

            // Extract encrypted payload
            byte[] encryptedPayload = new byte[encryptedData.length - 4 - ivLength];
            System.arraycopy(encryptedData, 4 + ivLength, encryptedPayload, 0, encryptedPayload.length);

            // Decrypt
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new IvParameterSpec(iv));
            byte[] decryptedData = cipher.doFinal(encryptedPayload);

            // Write decrypted data to output file
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                fos.write(decryptedData);
            }

            Timber.d("File decrypted successfully: %s", outputFile.getName());
            return true;

        } catch (Exception e) {
            Timber.e(e, "File decryption failed");
            return false;
        }
    }

    /**
     * Encrypt string data
     */
    public String encryptString(String plainText) {
        try {
            if (encryptionKey == null) {
                Timber.e("Encryption key not initialized");
                return null;
            }

            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, encryptionKey);

            byte[] iv = cipher.getIV();
            byte[] encryptedText = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            // Combine IV + encrypted data and encode as Base64
            byte[] combined = new byte[4 + iv.length + encryptedText.length];
            System.arraycopy(new byte[]{(byte) (iv.length >> 24), (byte) (iv.length >> 16),
                                       (byte) (iv.length >> 8), (byte) iv.length}, 0, combined, 0, 4);
            System.arraycopy(iv, 0, combined, 4, iv.length);
            System.arraycopy(encryptedText, 0, combined, 4 + iv.length, encryptedText.length);

            return android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT);

        } catch (Exception e) {
            Timber.e(e, "String encryption failed");
            return null;
        }
    }

    /**
     * Decrypt string data
     */
    public String decryptString(String encryptedText) {
        try {
            if (encryptionKey == null) {
                Timber.e("Encryption key not initialized");
                return null;
            }

            byte[] decodedData = android.util.Base64.decode(encryptedText, android.util.Base64.DEFAULT);

            if (decodedData.length < 4) {
                Timber.e("Invalid encrypted data format");
                return null;
            }

            // Extract IV length
            int ivLength = ((decodedData[0] & 0xFF) << 24) |
                          ((decodedData[1] & 0xFF) << 16) |
                          ((decodedData[2] & 0xFF) << 8) |
                          (decodedData[3] & 0xFF);

            // Extract IV and encrypted payload
            byte[] iv = new byte[ivLength];
            System.arraycopy(decodedData, 4, iv, 0, ivLength);

            byte[] encryptedPayload = new byte[decodedData.length - 4 - ivLength];
            System.arraycopy(decodedData, 4 + ivLength, encryptedPayload, 0, encryptedPayload.length);

            // Decrypt
            Cipher cipher = Cipher.getInstance(ENCRYPTION_ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, encryptionKey, new IvParameterSpec(iv));
            byte[] decryptedData = cipher.doFinal(encryptedPayload);

            return new String(decryptedData, StandardCharsets.UTF_8);

        } catch (Exception e) {
            Timber.e(e, "String decryption failed");
            return null;
        }
    }

    /**
     * Securely delete a file by overwriting its content
     */
    public boolean secureDeleteFile(File file) {
        try {
            if (!file.exists()) {
                return true;
            }

            long length = file.length();

            // Overwrite file with random data 3 times (DOD 5220.22-M standard)
            for (int pass = 0; pass < 3; pass++) {
                try (FileOutputStream fos = new FileOutputStream(file)) {
                    byte[] randomData = new byte[(int) Math.min(length, 8192)];
                    long remaining = length;
                    while (remaining > 0) {
                        new java.util.Random().nextBytes(randomData);
                        int toWrite = (int) Math.min(remaining, randomData.length);
                        fos.write(randomData, 0, toWrite);
                        remaining -= toWrite;
                    }
                }
            }

            // Finally delete the file
            boolean deleted = file.delete();
            if (deleted) {
                Timber.d("File securely deleted: %s", file.getName());
            }
            return deleted;

        } catch (IOException e) {
            Timber.e(e, "Failed to securely delete file");
            return false;
        }
    }

    /**
     * Read file bytes
     */
    private byte[] readFileBytes(File file) {
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            if (fis.read(data) != data.length) {
                Timber.e("Failed to read entire file");
                return null;
            }
            return data;
        } catch (IOException e) {
            Timber.e(e, "Failed to read file");
            return null;
        }
    }

    /**
     * Check if encryption key is initialized
     */
    public boolean isKeyInitialized() {
        return encryptionKey != null;
    }
}

