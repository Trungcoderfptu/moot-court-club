package com.mootcourtclub.web.service.impl;

import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.util.CommonConstants;
import org.springframework.http.HttpStatus;

import java.util.Locale;
import java.util.regex.Pattern;

final class StoragePathHelper {

    private static final String DEFAULT_SUBFOLDER = "general";
    private static final Pattern SAFE_SUBFOLDER_PATTERN = Pattern.compile("^[a-z0-9_-]+$");

    private StoragePathHelper() {
    }

    static String normalizeSubFolder(String subFolder) {
        if (subFolder == null || subFolder.trim().isEmpty()) {
            return DEFAULT_SUBFOLDER;
        }
        String normalized = subFolder.trim().toLowerCase(Locale.ROOT);
        if (!SAFE_SUBFOLDER_PATTERN.matcher(normalized).matches()) {
            throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
        }
        return normalized;
    }

    static String extractExtension(String originalFilename) {
        if (originalFilename == null) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == originalFilename.length() - 1) {
            throw new AppException(CommonConstants.E_FILE_INVALID_TYPE, HttpStatus.BAD_REQUEST);
        }
        return originalFilename.substring(lastDot + 1).toLowerCase(Locale.ROOT);
    }

    static void rejectTraversalOrControlChars(String path) {
        if (path.contains("..") || path.contains("\\")) {
            throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
        }
        for (int i = 0; i < path.length(); i++) {
            char ch = path.charAt(i);
            if (ch < 0x20 || ch == 0x7F) {
                throw new AppException(CommonConstants.E_FILE_PATH_TRAVERSAL, HttpStatus.BAD_REQUEST);
            }
        }
    }
}
