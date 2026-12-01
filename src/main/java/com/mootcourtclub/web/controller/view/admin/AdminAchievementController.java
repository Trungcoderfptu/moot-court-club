package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.AchievementSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.AchievementAdminService;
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
@RequestMapping("/admin/achievements")
@RequiredArgsConstructor
public class AdminAchievementController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_ACHIEVEMENT_LIST = "admin/achievement_list";
    private static final String VIEW_ACHIEVEMENT_FORM = "admin/achievement_form";
    private static final String REDIRECT_ACHIEVEMENT_LIST = "redirect:/admin/achievements";

    private final AchievementAdminService achievementAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String listAchievements(Model model) {
        model.addAttribute("achievements", achievementAdminService.getAllAchievements());
        return VIEW_ACHIEVEMENT_LIST;
    }

    @GetMapping("/create")
    public String createAchievementForm(Model model) {
        if (!model.containsAttribute("achievementForm")) {
            model.addAttribute("achievementForm", new AchievementSaveRequest());
        }
        return VIEW_ACHIEVEMENT_FORM;
    }

    @GetMapping("/{id}/edit")
    public String editAchievementForm(@PathVariable Integer id, Model model) {
        if (!model.containsAttribute("achievementForm")) {
            model.addAttribute("achievementForm", achievementAdminService.getAchievementFormById(id));
        }
        return VIEW_ACHIEVEMENT_FORM;
    }

    @PostMapping("/save")
    public String saveAchievement(
            @Valid @ModelAttribute("achievementForm") AchievementSaveRequest achievementForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            return VIEW_ACHIEVEMENT_FORM;
        }

        try {
            achievementAdminService.saveAchievement(achievementForm);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND
                    && AdminConstants.E_ACHIEVEMENT_NOT_FOUND.equals(ex.getErrorCode())) {
                throw ex;
            }
            String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
            rejectFieldIfApplicable(bindingResult, ex.getErrorCode(), resolvedMessage, achievementForm);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolvedMessage);
            return VIEW_ACHIEVEMENT_FORM;
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ACHIEVEMENT_SAVED)
        );
        return REDIRECT_ACHIEVEMENT_LIST;
    }

    @PostMapping("/{id}/delete")
    public String deleteAchievement(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        achievementAdminService.deleteAchievement(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ACHIEVEMENT_DELETED)
        );
        return REDIRECT_ACHIEVEMENT_LIST;
    }

    private void rejectFieldIfApplicable(
            BindingResult bindingResult,
            String errorCode,
            String resolvedMessage,
            AchievementSaveRequest achievementForm
    ) {
        if (CommonConstants.E_INVALID_URL.equals(errorCode)) {
            if (isUnsafeUrl(achievementForm.getImageUrl())) {
                bindingResult.rejectValue("imageUrl", errorCode, resolvedMessage);
                return;
            }
        }
        if (CommonConstants.E_REQUIRED_FIELD.equals(errorCode)) {
            if (achievementForm.getTitle() == null || achievementForm.getTitle().trim().isEmpty()) {
                bindingResult.rejectValue("title", errorCode, resolvedMessage);
                return;
            }
            if (achievementForm.getAchievedYear() == null || achievementForm.getAchievedYear().trim().isEmpty()) {
                bindingResult.rejectValue("achievedYear", errorCode, resolvedMessage);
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
