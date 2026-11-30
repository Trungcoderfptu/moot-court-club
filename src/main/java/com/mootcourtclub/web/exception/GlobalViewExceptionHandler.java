package com.mootcourtclub.web.exception;

import com.mootcourtclub.web.util.CommonConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.FlashMapManager;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.servlet.support.RequestContextUtils;

import java.net.URI;
import java.util.Locale;

@Slf4j
@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view")
@RequiredArgsConstructor
public class GlobalViewExceptionHandler {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_ERROR_404 = "error/404";
    private static final String VIEW_ERROR_500 = "error/500";

    private final MessageSource messageSource;

    @ExceptionHandler(AppException.class)
    public String handleAppException(
            AppException ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
        log.warn("View business error [{}] at {}: {}", ex.getErrorCode(), request.getRequestURI(), resolvedMessage);

        if (ex.getHttpStatus() == HttpStatus.NOT_FOUND) {
            return renderErrorView(response, model, HttpStatus.NOT_FOUND, resolvedMessage, VIEW_ERROR_404);
        }

        if (isPostRequest(request)) {
            String safeRedirectPath = extractSafeLocalRefererPath(request);
            if (safeRedirectPath != null) {
                saveFlashError(request, response, resolvedMessage);
                return "redirect:" + safeRedirectPath;
            }
        }

        return renderErrorView(response, model, ex.getHttpStatus(), resolvedMessage, VIEW_ERROR_500);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxUploadSize(
            MaxUploadSizeExceededException ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        String resolvedMessage = resolveMessage(CommonConstants.E_FILE_TOO_LARGE);
        log.warn("View upload size exceeded at {}: {}", request.getRequestURI(), ex.getMessage());

        if (isPostRequest(request)) {
            String safeRedirectPath = extractSafeLocalRefererPath(request);
            if (safeRedirectPath != null) {
                saveFlashError(request, response, resolvedMessage);
                return "redirect:" + safeRedirectPath;
            }
        }

        return renderErrorView(response, model, HttpStatus.BAD_REQUEST, resolvedMessage, VIEW_ERROR_500);
    }

    @ExceptionHandler({NoResourceFoundException.class, MethodArgumentTypeMismatchException.class})
    public String handleNotFoundOrTypeMismatch(
            Exception ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        if (ex instanceof MethodArgumentTypeMismatchException) {
            log.warn("View invalid path/query argument at {}: {}", request.getRequestURI(), ex.getMessage());
        }
        String resolvedMessage = resolveMessage(CommonConstants.E_RESOURCE_NOT_FOUND);
        return renderErrorView(response, model, HttpStatus.NOT_FOUND, resolvedMessage, VIEW_ERROR_404);
    }

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccessException(
            DataAccessException ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        log.error("View database error [{}] at {}", CommonConstants.DE_DATABASE_ERROR, request.getRequestURI(), ex);
        String resolvedMessage = resolveMessage(CommonConstants.DE_DATABASE_ERROR);
        return renderErrorView(response, model, HttpStatus.INTERNAL_SERVER_ERROR, resolvedMessage, VIEW_ERROR_500);
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(
            Exception ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model
    ) {
        log.error("View unexpected error [{}] at {}", CommonConstants.DE_SYSTEM_ERROR, request.getRequestURI(), ex);
        String resolvedMessage = resolveMessage(CommonConstants.DE_SYSTEM_ERROR);
        return renderErrorView(response, model, HttpStatus.INTERNAL_SERVER_ERROR, resolvedMessage, VIEW_ERROR_500);
    }

    private String renderErrorView(
            HttpServletResponse response,
            Model model,
            HttpStatus status,
            String message,
            String viewName
    ) {
        response.setStatus(status.value());
        model.addAttribute("statusCode", status.value());
        model.addAttribute("errorMessage", message);
        return viewName;
    }

    private boolean isPostRequest(HttpServletRequest request) {
        return "POST".equalsIgnoreCase(request.getMethod());
    }

    private String extractSafeLocalRefererPath(HttpServletRequest request) {
        String referer = request.getHeader("Referer");
        if (referer == null || referer.isBlank()) {
            return null;
        }
        try {
            URI uri = URI.create(referer);
            if (uri.getHost() != null && !uri.getHost().equalsIgnoreCase(request.getServerName())) {
                return null;
            }
            String path = uri.getRawPath();
            if (path == null || !path.startsWith("/") || path.startsWith("//")) {
                return null;
            }
            String query = uri.getRawQuery();
            return query != null ? path + "?" + query : path;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private void saveFlashError(HttpServletRequest request, HttpServletResponse response, String message) {
        FlashMap flashMap = RequestContextUtils.getOutputFlashMap(request);
        flashMap.put(CommonConstants.FLASH_ERROR_MESSAGE, message);
        FlashMapManager flashMapManager = RequestContextUtils.getFlashMapManager(request);
        if (flashMapManager != null) {
            flashMapManager.saveOutputFlashMap(flashMap, request, response);
        }
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
