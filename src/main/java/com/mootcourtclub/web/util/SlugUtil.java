package com.mootcourtclub.web.util;

import com.mootcourtclub.web.exception.AppException;
import org.springframework.http.HttpStatus;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tiện ích chuyển đổi tiêu đề Tiếng Việt có dấu thành URL slug chuẩn không dấu.
 */
public final class SlugUtil {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    private SlugUtil() {
    }

    public static String toSlug(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        String replaced = input.trim()
                .replace('đ', 'd')
                .replace('Đ', 'D');
        String normalized = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        String withoutDiacritics = COMBINING_MARKS.matcher(normalized).replaceAll("");
        String lower = withoutDiacritics.toLowerCase(Locale.ROOT);
        String hyphenated = NON_ALPHANUMERIC.matcher(lower).replaceAll("-");
        return EDGE_HYPHENS.matcher(hyphenated).replaceAll("");
    }

    /**
     * Chuẩn hóa slug từ giá trị người dùng nhập hoặc tự sinh từ nguồn dự phòng (vd: name/title).
     * Ném AppException(E001) nếu slug sau chuẩn hóa bị rỗng.
     */
    public static String resolveSlug(String rawSlug, String fallbackSource) {
        String source = (rawSlug != null && !rawSlug.trim().isEmpty()) ? rawSlug : fallbackSource;
        String slug = toSlug(source);
        if (slug.isEmpty()) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        return slug;
    }
}
