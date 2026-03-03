package com.securedocs.app.utils;

/**
 * Constants - Application-wide constants
 *
 * @author SecureDocs Team
 */
public class Constants {

    // Database
    public static final String DATABASE_NAME = "securedocs.db";
    public static final int DATABASE_VERSION = 1;

    // Preferences
    public static final String PREF_NAME = "securedocs_prefs";
    public static final String PREF_IS_FIRST_LAUNCH = "is_first_launch";
    public static final String PREF_PIN_CODE = "pin_code";
    public static final String PREF_VAULT_LOCK_ENABLED = "vault_lock_enabled";
    public static final String PREF_AUTO_LOCK_TIMEOUT = "auto_lock_timeout";
    public static final String PREF_LAST_ACTIVITY_TIME = "last_activity_time";
    public static final String PREF_THEME_MODE = "theme_mode";
    public static final String PREF_LANGUAGE = "language";

    // File Types
    public static final String FILE_TYPE_PDF = "pdf";
    public static final String FILE_TYPE_IMAGE = "image";
    public static final String FILE_TYPE_DOCUMENT = "document";
    public static final String FILE_TYPE_TEXT = "text";
    public static final String FILE_TYPE_UNKNOWN = "unknown";

    // MIME Types
    public static final String MIME_PDF = "application/pdf";
    public static final String MIME_JPEG = "image/jpeg";
    public static final String MIME_PNG = "image/png";
    public static final String MIME_WEBP = "image/webp";
    public static final String MIME_DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    public static final String MIME_DOC = "application/msword";
    public static final String MIME_TXT = "text/plain";

    // Auto-lock timeout values (in milliseconds)
    public static final long LOCK_TIMEOUT_IMMEDIATE = 0;
    public static final long LOCK_TIMEOUT_1_MIN = 60_000;
    public static final long LOCK_TIMEOUT_5_MIN = 300_000;
    public static final long LOCK_TIMEOUT_15_MIN = 900_000;
    public static final long LOCK_TIMEOUT_30_MIN = 1_800_000;

    // File paths
    public static final String ENCRYPTED_FILES_DIR = "encrypted_files";
    public static final String VAULT_FILES_DIR = "vault_files";
    public static final String CACHE_FILES_DIR = "cache_files";
    public static final String TEMP_FILES_DIR = "temp_files";

    // Permissions
    public static final int PERMISSION_REQUEST_READ_STORAGE = 1001;
    public static final int PERMISSION_REQUEST_WRITE_STORAGE = 1002;
    public static final int PERMISSION_REQUEST_CAMERA = 1003;

    // Request codes
    public static final int REQUEST_CODE_PICK_FILE = 2001;
    public static final int REQUEST_CODE_PICK_IMAGE = 2002;
    public static final int REQUEST_CODE_TAKE_PHOTO = 2003;
    public static final int REQUEST_CODE_SCAN_DOCUMENT = 2004;

    // Animation durations (in milliseconds)
    public static final long ANIMATION_DURATION_SHORT = 200;
    public static final long ANIMATION_DURATION_MEDIUM = 400;
    public static final long ANIMATION_DURATION_LONG = 600;

    // Search related
    public static final int SEARCH_DEBOUNCE_TIME = 300;
    public static final int SEARCH_RESULT_LIMIT = 50;

    // Theme modes
    public static final int THEME_MODE_LIGHT = 0;
    public static final int THEME_MODE_DARK = 1;
    public static final int THEME_MODE_AUTO = 2;

    // Default values
    public static final int DEFAULT_PAGE_SIZE = 20;
    public static final int MAX_FILE_NAME_LENGTH = 255;
    public static final int MAX_TAG_LENGTH = 50;
    public static final int MAX_CATEGORY_NAME_LENGTH = 100;

    // Simple app description
    public static final String app_description_simple = "Secure document management with encryption and PIN authentication.";

    private Constants() {
        // Prevent instantiation
    }
}
