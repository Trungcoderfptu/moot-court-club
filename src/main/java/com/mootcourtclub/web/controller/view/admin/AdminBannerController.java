package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.BannerSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.BannerAdminService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_BANNER_LIST = "admin/banner_list";
    private static final String VIEW_BANNER_FORM = "admin/banner_form";
    private static final String REDIRECT_BANNER_LIST = "redirect:/admin/banners";

    private final BannerAdminService bannerAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String listBanners(Model model) {
        model.addAttribute("banners", bannerAdminService.getAllBanners());
        return VIEW_BANNER_LIST;
    }

    @GetMapping("/create")
    public String createBannerForm(Model model) {
        if (!model.containsAttribute("bannerForm")) {
            model.addAttribute("bannerForm", new BannerSaveRequest());
        }
        return VIEW_BANNER_FORM;
    }

    @GetMapping("/{id}/edit")
    public String editBannerForm(@PathVariable Integer id, Model model) {
        if (!model.containsAttribute("bannerForm")) {
            model.addAttribute("bannerForm", bannerAdminService.getBannerFormById(id));
        }
        return VIEW_BANNER_FORM;
    }

    @PostMapping("/save")
    public String saveBanner(
            @Valid @ModelAttribute("bannerForm") BannerSaveRequest bannerForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            return VIEW_BANNER_FORM;
        }

        try {
            bannerAdminService.saveBanner(bannerForm);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND
                    && AdminConstants.E_BANNER_NOT_FOUND.equals(ex.getErrorCode())) {
                throw ex;
            }
            String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
            rejectFieldIfApplicable(bindingResult, ex.getErrorCode(), resolvedMessage, bannerForm);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolvedMessage);
            return VIEW_BANNER_FORM;
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_BANNER_SAVED)
        );
        return REDIRECT_BANNER_LIST;
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleBannerStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        bannerAdminService.toggleBannerStatus(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_BANNER_SAVED)
        );
        return REDIRECT_BANNER_LIST;
    }

    @PostMapping("/{id}/delete")
    public String deleteBanner(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        bannerAdminService.deleteBanner(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_BANNER_DELETED)
        );
        return REDIRECT_BANNER_LIST;
    }

    private void rejectFieldIfApplicable(
            BindingResult bindingResult,
            String errorCode,
            String resolvedMessage,
            BannerSaveRequest bannerForm
    ) {
        if (CommonConstants.E_INVALID_URL.equals(errorCode)) {
            if (isUnsafeUrl(bannerForm.getImageUrl())) {
                bindingResult.rejectValue("imageUrl", errorCode, resolvedMessage);
                return;
            }
            if (isUnsafeUrl(bannerForm.getTargetUrl())) {
                bindingResult.rejectValue("targetUrl", errorCode, resolvedMessage);
                return;
            }
        }
        if (CommonConstants.E_REQUIRED_FIELD.equals(errorCode)) {
            if (bannerForm.getImageUrl() == null || bannerForm.getImageUrl().trim().isEmpty()) {
                bindingResult.rejectValue("imageUrl", errorCode, resolvedMessage);
                return;
            }
            if (bannerForm.getTitle() == null || bannerForm.getTitle().trim().isEmpty()) {
                bindingResult.rejectValue("title", errorCode, resolvedMessage);
                return;
            }
        }
        bindingResult.reject(errorCode, resolvedMessage);
    }

    private boolean isUnsafeUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return false;
        }
        String trimmed = url.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        boolean isHttp = lower.startsWith("http://") || lower.startsWith("https://");
        boolean isSafeRelative = trimmed.startsWith("/") && !trimmed.startsWith("//");
        return !isHttp && !isSafeRelative;
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
