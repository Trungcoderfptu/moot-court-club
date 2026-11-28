package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.ChangePasswordRequest;
import com.mootcourtclub.web.service.admin.AdminAuthService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");

    private final AdminAuthService adminAuthService;
    private final MessageSource messageSource;

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Authentication authentication,
            Model model
    ) {
        if (isAuthenticated(authentication)) {
            return "redirect:/admin";
        }
        if (error != null) {
            model.addAttribute("loginError", resolveMessage(AdminConstants.E_INVALID_CREDENTIALS));
        }
        if (logout != null) {
            model.addAttribute("logoutMessage", resolveMessage(AdminConstants.S_LOGOUT_SUCCESS));
        }
        return "admin/login";
    }

    @GetMapping("/change-password")
    public String changePasswordPage(Model model) {
        if (!model.containsAttribute("changePasswordRequest")) {
            model.addAttribute("changePasswordRequest", new ChangePasswordRequest());
        }
        return "admin/change_password";
    }

    @PostMapping("/change-password")
    public String handleChangePassword(
            @Valid @ModelAttribute("changePasswordRequest") ChangePasswordRequest changePasswordRequest,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "admin/change_password";
        }

        adminAuthService.changePassword(authentication.getName(), changePasswordRequest);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_PASSWORD_CHANGED)
        );
        return "redirect:/admin/change-password";
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    private String resolveMessage(String code) {
        return messageSource.getMessage(code, null, code, DEFAULT_LOCALE);
    }
}
