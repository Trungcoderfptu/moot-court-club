package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.ExecutiveMemberSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ExecutiveMemberAdminService;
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
@RequestMapping("/admin/members")
@RequiredArgsConstructor
public class AdminMemberController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_MEMBER_LIST = "admin/member_list";
    private static final String VIEW_MEMBER_FORM = "admin/member_form";
    private static final String REDIRECT_MEMBER_LIST = "redirect:/admin/members";

    private final ExecutiveMemberAdminService memberAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String listMembers(Model model) {
        model.addAttribute("members", memberAdminService.getAllMembers());
        return VIEW_MEMBER_LIST;
    }

    @GetMapping("/create")
    public String createMemberForm(Model model) {
        if (!model.containsAttribute("memberForm")) {
            model.addAttribute("memberForm", new ExecutiveMemberSaveRequest());
        }
        return VIEW_MEMBER_FORM;
    }

    @GetMapping("/{id}/edit")
    public String editMemberForm(@PathVariable Integer id, Model model) {
        if (!model.containsAttribute("memberForm")) {
            model.addAttribute("memberForm", memberAdminService.getMemberFormById(id));
        }
        return VIEW_MEMBER_FORM;
    }

    @PostMapping("/save")
    public String saveMember(
            @Valid @ModelAttribute("memberForm") ExecutiveMemberSaveRequest memberForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            return VIEW_MEMBER_FORM;
        }

        try {
            memberAdminService.saveMember(memberForm);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND
                    && AdminConstants.E_MEMBER_NOT_FOUND.equals(ex.getErrorCode())) {
                throw ex;
            }
            String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
            rejectFieldIfApplicable(bindingResult, ex.getErrorCode(), resolvedMessage, memberForm);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolvedMessage);
            return VIEW_MEMBER_FORM;
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_MEMBER_SAVED)
        );
        return REDIRECT_MEMBER_LIST;
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleMemberStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        memberAdminService.toggleMemberStatus(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_MEMBER_SAVED)
        );
        return REDIRECT_MEMBER_LIST;
    }

    @PostMapping("/{id}/delete")
    public String deleteMember(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        memberAdminService.deleteMember(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_MEMBER_DELETED)
        );
        return REDIRECT_MEMBER_LIST;
    }

    private void rejectFieldIfApplicable(
            BindingResult bindingResult,
            String errorCode,
            String resolvedMessage,
            ExecutiveMemberSaveRequest memberForm
    ) {
        if (CommonConstants.E_INVALID_URL.equals(errorCode)) {
            if (isUnsafeUrl(memberForm.getAvatarUrl())) {
                bindingResult.rejectValue("avatarUrl", errorCode, resolvedMessage);
                return;
            }
        }
        if (CommonConstants.E_REQUIRED_FIELD.equals(errorCode)) {
            if (memberForm.getFullName() == null || memberForm.getFullName().trim().isEmpty()) {
                bindingResult.rejectValue("fullName", errorCode, resolvedMessage);
                return;
            }
            if (memberForm.getRoleTitle() == null || memberForm.getRoleTitle().trim().isEmpty()) {
                bindingResult.rejectValue("roleTitle", errorCode, resolvedMessage);
                return;
            }
            if (memberForm.getTerm() == null || memberForm.getTerm().trim().isEmpty()) {
                bindingResult.rejectValue("term", errorCode, resolvedMessage);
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
