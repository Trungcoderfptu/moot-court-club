package com.mootcourtclub.web.util;

/**
 * Hang so va ma thong bao danh rieng cho khu vuc quan tri CMS (/admin/**).
 * Dai ma su dung: S101-S199, E101-E199, DE101-DE199.
 */
public final class AdminConstants {

    private AdminConstants() {
    }

    public static final int DEFAULT_ADMIN_PAGE_SIZE = 10;
    public static final int MEDIA_PAGE_SIZE = 12;
    public static final int MAX_ADMIN_PAGE_SIZE = 50;
    public static final int TOP_VIEWED_ARTICLES_LIMIT = 5;

    // Ma thanh cong CMS (S100 - S199)
    public static final String S_LOGOUT_SUCCESS = "S100";
    public static final String S_PASSWORD_CHANGED = "S101";
    public static final String S_MEDIA_UPLOADED = "S102";
    public static final String S_MEDIA_DELETED = "S103";
    public static final String S_CATEGORY_SAVED = "S104";
    public static final String S_CATEGORY_DELETED = "S105";
    public static final String S_TAG_SAVED = "S106";
    public static final String S_TAG_DELETED = "S107";
    public static final String S_ARTICLE_CREATED = "S108";
    public static final String S_ARTICLE_UPDATED = "S109";
    public static final String S_ARTICLE_STATUS_CHANGED = "S110";
    public static final String S_ARTICLE_DELETED = "S111";
    public static final String S_BANNER_SAVED = "S112";
    public static final String S_BANNER_DELETED = "S113";
    public static final String S_MEMBER_SAVED = "S114";
    public static final String S_MEMBER_DELETED = "S115";
    public static final String S_ACHIEVEMENT_SAVED = "S116";
    public static final String S_ACHIEVEMENT_DELETED = "S117";
    public static final String S_SETTINGS_UPDATED = "S118";
    public static final String S_COMMENT_APPROVED = "S119";
    public static final String S_COMMENT_HIDDEN = "S120";
    public static final String S_COMMENT_DELETED = "S121";
    public static final String S_MENU_SAVED = "S122";
    public static final String S_MENU_DELETED = "S123";
    public static final String S_MENU_REORDERED = "S124";

    // Ma loi CMS (E101 - E199)
    public static final String E_INVALID_CREDENTIALS = "E101";
    public static final String E_ACCOUNT_DISABLED = "E102";
    public static final String E_OLD_PASSWORD_INCORRECT = "E103";
    public static final String E_PASSWORD_CONFIRM_MISMATCH = "E104";
    public static final String E_PASSWORD_SAME_AS_OLD = "E105";
    public static final String E_CATEGORY_NOT_FOUND = "E106";
    public static final String E_CATEGORY_SLUG_EXISTS = "E107";
    public static final String E_CATEGORY_HAS_ARTICLES = "E108"; // BR-02
    public static final String E_TAG_NOT_FOUND = "E109";
    public static final String E_TAG_SLUG_EXISTS = "E110";
    public static final String E_ARTICLE_NOT_FOUND = "E111";
    public static final String E_ARTICLE_SLUG_EXISTS = "E112";
    public static final String E_INVALID_ARTICLE_STATUS = "E113";
    public static final String E_MEDIA_NOT_FOUND = "E114";
    public static final String E_BANNER_NOT_FOUND = "E115";
    public static final String E_MEMBER_NOT_FOUND = "E116";
    public static final String E_ACHIEVEMENT_NOT_FOUND = "E117";
    public static final String E_COMMENT_NOT_FOUND = "E118";
    public static final String E_PASSWORD_WEAK = "E119";
    public static final String E_MENU_NOT_FOUND = "E120";
    public static final String E_MENU_PARENT_INVALID = "E121"; // BR-03
    public static final String E_MENU_DEPTH_EXCEEDED = "E122"; // BR-03
    public static final String E_MENU_URL_INVALID = "E123";
    public static final String E_MENU_TARGET_REQUIRED = "E124";
    public static final String E_MENU_TARGET_NOT_FOUND = "E125";
    public static final String E_MENU_DELETE_MODE_REQUIRED = "E126";
    public static final int MENU_ARTICLE_OPTION_LIMIT = 200;
}
