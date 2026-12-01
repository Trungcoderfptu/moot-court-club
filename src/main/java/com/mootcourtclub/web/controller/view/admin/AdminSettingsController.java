package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.ClubSettingsUpdateRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ClubSettingsAdminService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin/settings")
@RequiredArgsConstructor
public class AdminSettingsController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_SETTINGS_FORM = "admin/settings_form";
    private static final String REDIRECT_SETTINGS = "redirect:/admin/settings";

    private final ClubSettingsAdminService clubSettingsAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String showSettingsForm(Model model) {
        if (!model.containsAttribute("settingsForm")) {
            model.addAttribute("settingsForm", clubSettingsAdminService.getSettingsForm());
        }
        model.addAttribute("useQuillEditor", true);
        return VIEW_SETTINGS_FORM;
    }

    @PostMapping
    public String updateSettings(
            @Valid @ModelAttribute("settingsForm") ClubSettingsUpdateRequest settingsForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        model.addAttribute("useQuillEditor", true);

        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            return VIEW_SETTINGS_FORM;
        }

        try {
            clubSettingsAdminService.updateSettings(settingsForm);
        } catch (AppException ex) {
            String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
            rejectFieldIfApplicable(bindingResult, ex.getErrorCode(), resolvedMessage, settingsForm);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolvedMessage);
            return VIEW_SETTINGS_FORM;
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_SETTINGS_UPDATED)
        );
        return REDIRECT_SETTINGS;
    }

    private void rejectFieldIfApplicable(
            BindingResult bindingResult,
            String errorCode,
            String resolvedMessage,
            ClubSettingsUpdateRequest settingsForm
    ) {
        if (CommonConstants.E_INVALID_EMAIL.equals(errorCode)) {
            bindingResult.rejectValue("contactEmail", errorCode, resolvedMessage);
            return;
        }
        if (CommonConstants.E_INVALID_URL.equals(errorCode)) {
            bindingResult.rejectValue("contactFacebook", errorCode, resolvedMessage);
            return;
        }
        if (CommonConstants.E_REQUIRED_FIELD.equals(errorCode) || CommonConstants.E_INVALID_LENGTH.equals(errorCode)) {
            if (settingsForm.getClubName() == null || settingsForm.getClubName().trim().isEmpty() || settingsForm.getClubName().trim().length() > 200) {
                bindingResult.rejectValue("clubName", errorCode, resolvedMessage);
                return;
            }
        }
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
