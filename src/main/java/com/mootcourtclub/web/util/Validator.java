package com.mootcourtclub.web.util;

import com.mootcourtclub.web.exception.AppException;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tiện ích kiểm tra dữ liệu đầu vào Tầng 1 (không trạng thái).
 */
public final class Validator {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    private static final int MAGIC_HEADER_LENGTH = 12;

    private Validator() {
    }

    public static void requireNonBlank(String value, String errorCode) {
        if (value == null || value.trim().isEmpty()) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST);
        }
    }

    public static void validateLength(String value, int min, int max, String errorCode) {
        requireNonBlank(value, errorCode);
        int length = value.trim().length();
        if (length < min || length > max) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST, min, max);
        }
    }

    public static void validateRequiredEmail(String email, String errorCode) {
        requireNonBlank(email, errorCode);
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * QA-08: link mục menu chỉ được là đường dẫn nội bộ (/...), http://, https:// hoặc mailto:.
     * Chặn javascript:, data:, link protocol-relative (//, /\) và ký tự điều khiển hay khoảng trắng
     * chèn giữa chuỗi mà trình duyệt có thể bỏ qua.
     */
    public static boolean isSafeMenuUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        String trimmed = url.trim();
        if (trimmed.chars().anyMatch(c -> Character.isISOControl(c) || Character.isWhitespace(c))) {
            return false;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://")) {
            return lower.length() > lower.indexOf("//") + 2;
        }
        if (lower.startsWith("mailto:")) {
            return lower.length() > "mailto:".length();
        }
        return trimmed.startsWith("/") && !trimmed.startsWith("//") && !trimmed.contains("\\");
    }

    public static void validateMenuUrl(String url, String errorCode) {
        if (!isSafeMenuUrl(url)) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST);
        }
    }

    public static void validateOptionalEmail(String email, String errorCode) {
        if (email == null || email.trim().isEmpty()) {
            return;
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST);
        }
    }

    public static void validateSafeUrl(String url, String errorCode) {
        if (url == null || url.trim().isEmpty()) {
            return;
        }
        String trimmed = url.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        boolean isHttp = lower.startsWith("http://") || lower.startsWith("https://");
        boolean isSafeRelative = trimmed.startsWith("/") && !trimmed.startsWith("//");
        if (!isHttp && !isSafeRelative) {
            throw new AppException(errorCode, HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Kiểm tra tệp ảnh tải lên theo 4 lớp (QA-10): kích thước <= 5MB, phần mở rộng,
     * MIME type và chữ ký Magic Bytes đầu tệp.
     */
    public static void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new AppException(CommonConstants.E_FILE_EMPTY, HttpStatus.BAD_REQUEST);
        }
        if (file.getSize() > CommonConstants.MAX_IMAGE_SIZE_BYTES) {
            throw new AppException(CommonConstants.E_FILE_TOO_LARGE, HttpStatus.BAD_REQUEST);
        }

        String extension = extractAndValidateExtension(file.getOriginalFilename());
        String contentType = normalizeMimeType(file.getContentType());
        if (!CommonConstants.ALLOWED_IMAGE_MIME_TYPES.contains(contentType)) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }

        byte[] header = readHeaderBytes(file);
        if (!matchesMagicBytes(extension, contentType, header)) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
    }

    private static String extractAndValidateExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.trim().isEmpty()) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
        if (originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
        }
        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == originalFilename.length() - 1) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
        String extension = originalFilename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
        if (!CommonConstants.ALLOWED_IMAGE_EXTENSIONS.contains(extension)) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
        return extension;
    }

    private static String normalizeMimeType(String contentType) {
        if (contentType == null) {
            return "";
        }
        int semicolonIndex = contentType.indexOf(';');
        String baseMime = semicolonIndex >= 0 ? contentType.substring(0, semicolonIndex) : contentType;
        return baseMime.trim().toLowerCase(Locale.ROOT);
    }

    private static byte[] readHeaderBytes(MultipartFile file) {
        byte[] buffer = new byte[MAGIC_HEADER_LENGTH];
        try (InputStream is = file.getInputStream()) {
            int totalRead = 0;
            while (totalRead < MAGIC_HEADER_LENGTH) {
                int bytesRead = is.read(buffer, totalRead, MAGIC_HEADER_LENGTH - totalRead);
                if (bytesRead == -1) {
                    break;
                }
                totalRead += bytesRead;
            }
            byte[] actual = new byte[totalRead];
            System.arraycopy(buffer, 0, actual, 0, totalRead);
            return actual;
        } catch (IOException ex) {
            throw new AppException(
                    CommonConstants.DE_FILE_STORAGE_ERROR,
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    ex
            );
        }
    }

    private static boolean matchesMagicBytes(String extension, String contentType, byte[] header) {
        if (("jpg".equals(extension) || "jpeg".equals(extension)) && "image/jpeg".equals(contentType)) {
            return isJpegMagic(header);
        }
        if ("png".equals(extension) && "image/png".equals(contentType)) {
            return isPngMagic(header);
        }
        if ("webp".equals(extension) && "image/webp".equals(contentType)) {
            return isWebpMagic(header);
        }
        return false;
    }

    private static boolean isJpegMagic(byte[] header) {
        return header.length >= 3
                && (header[0] & 0xFF) == 0xFF
                && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF;
    }

    private static boolean isPngMagic(byte[] header) {
        return header.length >= 8
                && (header[0] & 0xFF) == 0x89
                && header[1] == 0x50
                && header[2] == 0x4E
                && header[3] == 0x47
                && header[4] == 0x0D
                && header[5] == 0x0A
                && header[6] == 0x1A
                && header[7] == 0x0A;
    }

    private static boolean isWebpMagic(byte[] header) {
        if (header.length < 12) {
            return false;
        }
        String riff = new String(header, 0, 4, StandardCharsets.US_ASCII);
        String webp = new String(header, 8, 4, StandardCharsets.US_ASCII);
        return "RIFF".equals(riff) && "WEBP".equals(webp);
    }
}
