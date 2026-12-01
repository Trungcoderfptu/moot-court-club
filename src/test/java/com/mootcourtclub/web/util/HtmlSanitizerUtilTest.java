package com.mootcourtclub.web.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HtmlSanitizerUtilTest {

    @Test
    void sanitize_shouldStripDangerousScriptsEventsAndJavascriptProtocol() {
        String dirty = "<p class=\"ql-align-center evil-class\" onclick=\"alert(1)\">Nội dung</p>"
                + "<script>alert('xss')</script>"
                + "<img src=\"/uploads/articles/pic.jpg\" alt=\"Ảnh minh họa\" onerror=\"alert(1)\">"
                + "<a href=\"javascript:alert(1)\">Link độc</a>"
                + "<a href=\"https://example.com\" target=\"_blank\">Link ngoài</a>";

        String cleaned = HtmlSanitizerUtil.sanitize(dirty);

        assertFalse(cleaned.contains("<script"));
        assertFalse(cleaned.contains("onclick"));
        assertFalse(cleaned.contains("onerror"));
        assertFalse(cleaned.contains("javascript:"));
        assertFalse(cleaned.contains("evil-class"));
        assertTrue(cleaned.contains("class=\"ql-align-center\""));
        assertTrue(cleaned.contains("src=\"/uploads/articles/pic.jpg\""));
        assertTrue(cleaned.contains("alt=\"Ảnh minh họa\""));
        assertTrue(cleaned.contains("rel=\"noopener noreferrer\""));
    }

    @Test
    void sanitize_shouldPreserveRelativePlaceholderAndQuillIndentClasses() {
        String html = "<p class=\"ql-indent-2\">Đoạn văn thụt lề</p>"
                + "<img src=\"/images/placeholders/article-1.svg\" title=\"Ảnh mẫu\">";

        String cleaned = HtmlSanitizerUtil.sanitize(html);

        assertTrue(cleaned.contains("class=\"ql-indent-2\""));
        assertTrue(cleaned.contains("src=\"/images/placeholders/article-1.svg\""));
        assertTrue(cleaned.contains("title=\"Ảnh mẫu\""));
    }

    @Test
    void sanitize_shouldReturnEmptyWhenInputNullOrBlank() {
        assertEquals("", HtmlSanitizerUtil.sanitize(null));
        assertEquals("", HtmlSanitizerUtil.sanitize("   "));
    }

    @Test
    void hasVisibleContent_shouldRejectEmptyQuillParagraphsAndAcceptTextOrImage() {
        assertFalse(HtmlSanitizerUtil.hasVisibleContent("<p><br></p>"));
        assertFalse(HtmlSanitizerUtil.hasVisibleContent("<p>&nbsp;</p>"));
        assertTrue(HtmlSanitizerUtil.hasVisibleContent("<p>Nội dung hợp lệ</p>"));
        assertTrue(HtmlSanitizerUtil.hasVisibleContent("<p><img src=\"/uploads/articles/pic.png\"></p>"));
    }

    @Test
    void sanitize_shouldConvertQuillBulletListAndMixedListsWhileStrippingXssAndNbsp() {
        String quillHtml = "<ol>"
                + "<li data-list=\"bullet\"><span class=\"ql-ui\" contenteditable=\"false\"></span>Ý&nbsp;chính 1<script>alert(1)</script></li>"
                + "<li data-list=\"bullet\" class=\"ql-indent-1\"><span class=\"ql-ui\" contenteditable=\"false\"></span>Ý phụ</li>"
                + "<li data-list=\"ordered\"><span class=\"ql-ui\" contenteditable=\"false\"></span>Bước 1</li>"
                + "</ol>";

        String cleaned = HtmlSanitizerUtil.sanitize(quillHtml);

        assertFalse(cleaned.contains("<script"));
        assertFalse(cleaned.contains("data-list"));
        assertFalse(cleaned.contains("ql-ui"));
        assertFalse(cleaned.contains("&nbsp;"));
        assertTrue(cleaned.contains("<ul><li>Ý chính 1</li><li class=\"ql-indent-1\">Ý phụ</li></ul>"));
        assertTrue(cleaned.contains("<ol><li>Bước 1</li></ol>"));
    }
}
