package com.mootcourtclub.web.util;

import java.util.List;

/**
 * Hang so va ma thong bao danh rieng cho cong thong tin cong khai (Portal).
 * Dai ma su dung: S201-S299, E201-E299.
 */
public final class PortalConstants {

    private PortalConstants() {
    }

    // Gioi han hien thi trang chu & phan trang cong khai
    public static final int HOME_BANNER_LIMIT = 5;
    public static final int HOME_FEATURED_ARTICLE_LIMIT = 3;
    public static final int HOME_LATEST_ARTICLE_LIMIT = 6;
    public static final int PUBLIC_ARTICLE_PAGE_SIZE = 9;
    public static final int RELATED_ARTICLE_LIMIT = 4;
    public static final int PUBLIC_COMMENT_PAGE_SIZE = 20;

    // Do dai toi da cua tu khoa tim kiem cong khai
    public static final int PUBLIC_SEARCH_KEYWORD_MAX_LENGTH = 100;

    // Rate-limit binh luan (BR-01: toi da 3 binh luan / 5 phut)
    public static final int COMMENT_RATE_LIMIT_MAX = 3;
    public static final int COMMENT_RATE_LIMIT_WINDOW_MINUTES = 5;

    // Ma thanh cong Portal (S201 - S299)
    public static final String S_COMMENT_SUBMITTED = "S201";

    // Khoa tieu de giao dien Portal trong messages_portal.properties
    public static final String MSG_ARTICLE_LIST_TITLE = "portal.article.list.title";
    public static final String MSG_ARTICLE_TAG_TITLE = "portal.article.tag.title";

    // Ma loi Portal (E201 - E299)
    public static final String E_PUBLIC_ARTICLE_NOT_FOUND = "E201";
    public static final String E_PUBLIC_CATEGORY_NOT_FOUND = "E202";
    public static final String E_PUBLIC_TAG_NOT_FOUND = "E203";
    public static final String E_COMMENT_RATE_LIMITED = "E204";
    public static final String E_COMMENT_SPAM_DETECTED = "E205";

    // Club setting keys for club_settings table
    public static final String KEY_CLUB_NAME = "club_name";
    public static final String KEY_CLUB_SCHOOL_NAME = "club_school_name";
    public static final String KEY_CLUB_SLOGAN = "club_slogan";
    public static final String KEY_CLUB_SHORT_INTRO = "club_short_intro";
    public static final String KEY_ABOUT_US_HTML = "about_us_html";
    public static final String KEY_CONTACT_EMAIL = "contact_email";
    public static final String KEY_CONTACT_FACEBOOK = "contact_facebook";
    public static final String KEY_CONTACT_ADDRESS = "contact_address";

    public static final List<String> ALL_CLUB_SETTING_KEYS = List.of(
            KEY_CLUB_NAME,
            KEY_CLUB_SCHOOL_NAME,
            KEY_CLUB_SLOGAN,
            KEY_CLUB_SHORT_INTRO,
            KEY_ABOUT_US_HTML,
            KEY_CONTACT_EMAIL,
            KEY_CONTACT_FACEBOOK,
            KEY_CONTACT_ADDRESS
    );
}
