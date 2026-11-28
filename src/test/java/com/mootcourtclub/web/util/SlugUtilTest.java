package com.mootcourtclub.web.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
