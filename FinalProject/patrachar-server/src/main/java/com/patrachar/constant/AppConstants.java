package com.patrachar.constant;

public final class AppConstants {

    // Private constructor to prevent object creation
    private AppConstants() {
        throw new UnsupportedOperationException("AppConstants class cannot be instantiated");
    }

    // ==================== Cookies ====================

    public static final String USER_COOKIE_NAME = "Patrachar";
    public static final String ADMIN_COOKIE_NAME = "adminToken";


    // ==================== Cloudinary & E2EE ====================

    public static final String CLOUDINARY_FOLDER = "Patrachar";
    public static final String E2EE_PREFIX = "ENC:";


    // ==================== Limits & Rules ====================

    public static final int MAX_FILES_PER_MESSAGE = 5;

    public static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;

    public static final int MIN_GROUP_INVITED_MEMBERS = 2;

    public static final int MAX_GROUP_MEMBERS = 100;

    public static final int MIN_GROUP_MEMBERS_FOR_REMOVE = 3;

    public static final int MAX_PINNED_MESSAGES = 5;

    public static final int DEFAULT_PAGE_LIMIT = 20;

    public static final int BCRYPT_STRENGTH = 10;
}