package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.CommentCreateRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.portal.CommentPublicService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.PortalConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Controller for public guest comments on articles.
 */
@Controller
@RequiredArgsConstructor
public class PublicCommentController {

    private static final String REDIRECT_ARTICLE_COMMENTS = "redirect:/tin-tuc/{slug}#comments";
    private static final String REDIRECT_ARTICLE_COMMENT_FORM = "redirect:/tin-tuc/{slug}#comment-form";

    private final CommentPublicService commentPublicService;
    private final MessageSource messageSource;

    /**
     * Handles guest comment submission for a published article.
     * Follows PRG pattern and preserves form inputs on error.
     *
     * @param slug               article slug
     * @param form               comment submission form
     * @param bindingResult      validation binding result
     * @param request            HTTP servlet request
     * @param redirectAttributes redirect attributes for flash messages
     * @return redirect view name
     */
    @PostMapping("/tin-tuc/{slug}/binh-luan")
    public String submitComment(
            @PathVariable("slug") String slug,
            @Valid @ModelAttribute("commentForm") CommentCreateRequest form,
            BindingResult bindingResult,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes
    ) {
        redirectAttributes.addAttribute("slug", slug);

        if (bindingResult.hasErrors()) {
            String errorMsg = resolveFirstErrorMessage(bindingResult);
            Map<String, String> fieldErrors = extractFieldErrors(bindingResult);
            preserveFormAndError(redirectAttributes, form, errorMsg, fieldErrors);
            return REDIRECT_ARTICLE_COMMENT_FORM;
        }

        String clientIp = request.getRemoteAddr();

        try {
            commentPublicService.submitComment(slug, form, clientIp);
            String successMsg = messageSource.getMessage(
                    PortalConstants.S_COMMENT_SUBMITTED,
                    null,
                    LocaleContextHolder.getLocale()
            );
            redirectAttributes.addFlashAttribute(CommonConstants.FLASH_SUCCESS_MESSAGE, successMsg);
            return REDIRECT_ARTICLE_COMMENTS;
        } catch (AppException ex) {
            String errorMsg = messageSource.getMessage(
                    ex.getErrorCode(),
                    ex.getArgs(),
                    ex.getMessage(),
                    LocaleContextHolder.getLocale()
            );
            preserveFormAndError(redirectAttributes, form, errorMsg, null);
            return REDIRECT_ARTICLE_COMMENT_FORM;
        }
    }

    private void preserveFormAndError(
            RedirectAttributes redirectAttributes,
            CommentCreateRequest form,
            String errorMsg,
            Map<String, String> fieldErrors
    ) {
        redirectAttributes.addFlashAttribute(CommonConstants.FLASH_ERROR_MESSAGE, errorMsg);
        if (fieldErrors != null && !fieldErrors.isEmpty()) {
            redirectAttributes.addFlashAttribute("commentFieldErrors", fieldErrors);
        }
        CommentCreateRequest safeForm = CommentCreateRequest.builder()
                .authorName(form.getAuthorName())
                .authorEmail(form.getAuthorEmail())
                .content(form.getContent())
                .honeypot(null)
                .build();
        redirectAttributes.addFlashAttribute("commentForm", safeForm);
    }

    private Map<String, String> extractFieldErrors(BindingResult bindingResult) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            fieldErrors.putIfAbsent(
                    fieldError.getField(),
                    messageSource.getMessage(fieldError, LocaleContextHolder.getLocale())
            );
        }
        return fieldErrors;
    }

    private String resolveFirstErrorMessage(BindingResult bindingResult) {
        FieldError fieldError = bindingResult.getFieldError();
        if (fieldError != null) {
            return messageSource.getMessage(fieldError, LocaleContextHolder.getLocale());
        }
        return messageSource.getMessage(
                CommonConstants.E_VALIDATION_FAILED,
                null,
                LocaleContextHolder.getLocale()
        );
    }
}
