package com.mootcourtclub.web.util;

import com.mootcourtclub.web.exception.AppException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SlugUtilTest {

    @Test
    void toSlug_shouldConvertVietnameseCharactersIncludingDd() {
        assertEquals(
                "phien-toa-gia-dinh-cap-truong-nam-2026",
                SlugUtil.toSlug("Phiên tòa Giả định cấp Trường năm 2026")
        );
        assertEquals(
                "dinh-huong-ky-nang-tranh-tung-doi-dap",
                SlugUtil.toSlug("  Định hướng kỹ năng tranh tụng & đối đáp! ")
        );
    }

    @Test
    void toSlug_shouldReturnEmptyWhenBlankOrNull() {
        assertEquals("", SlugUtil.toSlug(null));
        assertEquals("", SlugUtil.toSlug("   "));
    }

    @Test
    void resolveSlug_shouldUseFallbackAndThrowWhenEmptyAfterNormalize() {
        assertEquals("ky-nang-tranh-tung", SlugUtil.resolveSlug("  ", "Kỹ năng Tranh tụng"));
        assertEquals("slug-tuy-chinh", SlugUtil.resolveSlug("Slug Tùy Chỉnh", "Tên khác"));

        AppException ex = assertThrows(AppException.class, () -> SlugUtil.resolveSlug("   ", "!!!@@@###"));
        assertEquals(CommonConstants.E_VALIDATION_FAILED, ex.getErrorCode());
    }
}
