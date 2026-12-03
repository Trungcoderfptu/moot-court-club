package com.mootcourtclub.web.util;

import com.mootcourtclub.web.exception.AppException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorTest {

    @Test
    void isSafeMenuUrl_shouldAllowOnlyInternalHttpAndMailtoLinks() {
        for (String ok : new String[]{"/", "/tin-tuc", " /danh-muc/ky-nang ", "http://example.com",
                "https://example.com/a?b=1#c", "HTTPS://EXAMPLE.COM", "mailto:clb@example.com"}) {
            assertEquals(true, Validator.isSafeMenuUrl(ok), ok);
        }
        for (String bad : new String[]{null, "", "javascript:alert(1)", " JAVASCRIPT:alert(1)", "java\nscript:alert(1)",
                "vbscript:x", "data:text/html;base64,x", "//evil.example", "/\\evil.example", "\\\\evil",
                "https://", "mailto:", "tin-tuc", "/a b", "ftp://example.com"}) {
            assertEquals(false, Validator.isSafeMenuUrl(bad), String.valueOf(bad));
        }
    }

    @Test
    void validateImageFile_shouldAcceptValidPngJpegAndWebpMagicBytes() {
        byte[] jpegHeader = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0x00, 0x10};
        MockMultipartFile jpeg = new MockMultipartFile("file", "photo.jpg", "image/jpeg", jpegHeader);
        assertDoesNotThrow(() -> Validator.validateImageFile(jpeg));

        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00};
        MockMultipartFile png = new MockMultipartFile("file", "banner.png", "image/png", pngHeader);
        assertDoesNotThrow(() -> Validator.validateImageFile(png));

        byte[] webpHeader = new byte[]{
                'R', 'I', 'F', 'F', 0x24, 0x00, 0x00, 0x00, 'W', 'E', 'B', 'P', 0x56
        };
        MockMultipartFile webp = new MockMultipartFile("file", "cover.webp", "image/webp", webpHeader);
        assertDoesNotThrow(() -> Validator.validateImageFile(webp));
    }

    @Test
    void validateImageFile_shouldRejectSpoofedMagicBytesAndPathTraversalAndOversize() {
        MockMultipartFile spoofed = new MockMultipartFile(
                "file", "fake.jpg", "image/jpeg", "<script>alert(1)</script>".getBytes()
        );
        AppException spoofedEx = assertThrows(AppException.class, () -> Validator.validateImageFile(spoofed));
        assertEquals(CommonConstants.E_FILE_INVALID_TYPE, spoofedEx.getErrorCode());

        byte[] pngHeader = new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
        MockMultipartFile traversal = new MockMultipartFile(
                "file", "../evil.png", "image/png", pngHeader
        );
        AppException traversalEx = assertThrows(AppException.class, () -> Validator.validateImageFile(traversal));
        assertEquals(CommonConstants.E_FILE_PATH_TRAVERSAL, traversalEx.getErrorCode());

        byte[] oversizedBytes = new byte[(int) CommonConstants.MAX_IMAGE_SIZE_BYTES + 1];
        oversizedBytes[0] = (byte) 0xFF;
        oversizedBytes[1] = (byte) 0xD8;
        oversizedBytes[2] = (byte) 0xFF;
        MockMultipartFile oversized = new MockMultipartFile(
                "file", "big.jpg", "image/jpeg", oversizedBytes
        );
        AppException oversizedEx = assertThrows(AppException.class, () -> Validator.validateImageFile(oversized));
        assertEquals(CommonConstants.E_FILE_TOO_LARGE, oversizedEx.getErrorCode());
    }

    @Test
    void validateSafeUrl_shouldBlockJavascriptAndProtocolRelativeUrls() {
        assertDoesNotThrow(() -> Validator.validateSafeUrl("/ve-chung-toi", CommonConstants.E_INVALID_URL));
        assertDoesNotThrow(() -> Validator.validateSafeUrl("https://facebook.com/moot", CommonConstants.E_INVALID_URL));

        assertThrows(AppException.class, () -> Validator.validateSafeUrl("javascript:alert(1)", CommonConstants.E_INVALID_URL));
        assertThrows(AppException.class, () -> Validator.validateSafeUrl("//evil.com/phish", CommonConstants.E_INVALID_URL));
    }
}
