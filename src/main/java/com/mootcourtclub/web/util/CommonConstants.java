package com.mootcourtclub.web.util;

import java.util.Set;

/**
 * Hang so dung chung toan he thong, ma thanh cong va ma loi loi (S0xx, E0xx, DE0xx).
 */
public final class CommonConstants {

    private CommonConstants() {
    }

    // Menu dieu huong dong (FR-01.06, BR-03)
    public static final int MENU_MAX_DEPTH = 3;
    public static final java.util.List<String> MENU_LINK_TYPES = java.util.List.of(
            "INTERNAL_PAGE", "CATEGORY", "ARTICLE", "CUSTOM_URL", "GROUP_ONLY"
    );
    // Trang noi bo co san ma muc menu loai INTERNAL_PAGE duoc tro toi
    public static final java.util.List<String> MENU_INTERNAL_PAGES = java.util.List.of(
            "/", "/ve-chung-toi", "/ban-chu-nhiem", "/thanh-tuu", "/tin-tuc", "/lien-he"
    );

    // 1. Cau hinh & Gioi han dung chung
    public static final String FLASH_SUCCESS_MESSAGE = "SUCCESS_MESSAGE";
    public static final String FLASH_ERROR_MESSAGE = "ERROR_MESSAGE";
    public static final String SESSION_VIEWED_ARTICLES = "VIEWED_ARTICLE_IDS";

    public static final long MAX_IMAGE_SIZE_BYTES = 5L * 1024L * 1024L; // 5MB
    public static final Set<String> ALLOWED_IMAGE_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    public static final Set<String> ALLOWED_IMAGE_MIME_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm";
    public static final String TIMEZONE_ID = "Asia/Ho_Chi_Minh";

    // 2. Ma thong bao thanh cong dung chung (S001 - S099)
    public static final String S_OPERATION_SUCCESS = "S001";

    // 3. Ma loi nghiep vu & validation dung chung (E001 - E099)
    public static final String E_VALIDATION_FAILED = "E001";
    public static final String E_REQUIRED_FIELD = "E002";
    public static final String E_INVALID_LENGTH = "E003";
    public static final String E_INVALID_EMAIL = "E004";
    public static final String E_INVALID_URL = "E005";
    public static final String E_RESOURCE_NOT_FOUND = "E006";
    public static final String E_ACCESS_DENIED = "E007";
    public static final String E_FILE_EMPTY = "E008";
    public static final String E_FILE_TOO_LARGE = "E009";
    public static final String E_FILE_INVALID_TYPE = "E010";
    public static final String E_FILE_PATH_TRAVERSAL = "E011";
    public static final String E_UNAUTHORIZED = "E012";

    // 4. Ma loi he thong & CSDL (DE001 - DE099)
    public static final String DE_DATABASE_ERROR = "DE001";
    public static final String DE_FILE_STORAGE_ERROR = "DE002";
    public static final String DE_SYSTEM_ERROR = "DE999";
}
