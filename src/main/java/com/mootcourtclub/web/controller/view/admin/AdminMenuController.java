package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.MenuItemSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.MenuAdminService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.Map;

/**
 * Quản lý cây menu điều hướng (FR-04.08).
 */
@Controller
@RequestMapping("/admin/menus")
@RequiredArgsConstructor
public class AdminMenuController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_MENU_LIST = "admin/menu_list";
    private static final String VIEW_MENU_FORM = "admin/menu_form";
    private static final String REDIRECT_MENU_LIST = "redirect:/admin/menus";
    private static final String FORM_ATTRIBUTE = "menuForm";
    private static final String DEFAULT_LINK_TYPE = "INTERNAL_PAGE";

    /** Ô đích tương ứng với từng loại liên kết, để đặt lỗi đúng trường (EI-05). */
    private static final Map<String, String> TARGET_FIELDS = Map.of(
            "INTERNAL_PAGE", "internalPage",
            "CATEGORY", "categoryId",
            "ARTICLE", "articleId",
            "CUSTOM_URL", "customUrl"
    );

    private final MenuAdminService menuAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String listMenus(Model model) {
        model.addAttribute("menuItems", menuAdminService.getMenuList());
        return VIEW_MENU_LIST;
    }

    @GetMapping("/create")
    public String createMenuForm(@RequestParam(required = false) Integer parentId, Model model) {
        MenuItemSaveRequest form = MenuItemSaveRequest.builder()
                .parentId(parentId)
                .linkType(DEFAULT_LINK_TYPE)
                .build();
        model.addAttribute(FORM_ATTRIBUTE, form);
        return showForm(form, model);
    }

    @GetMapping("/{id}/edit")
    public String editMenuForm(@PathVariable Integer id, Model model) {
        MenuItemSaveRequest form = menuAdminService.getFormById(id);
        model.addAttribute(FORM_ATTRIBUTE, form);
        return showForm(form, model);
    }

    @PostMapping("/save")
    public String saveMenu(
            @Valid @ModelAttribute(FORM_ATTRIBUTE) MenuItemSaveRequest menuForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            return showForm(menuForm, model);
        }
        try {
            menuAdminService.save(menuForm);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND) {
                throw ex;
            }
            String message = resolveMessage(ex.getErrorCode(), ex.getArgs());
            rejectField(bindingResult, ex.getErrorCode(), message, menuForm);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, message);
            return showForm(menuForm, model);
        }
        return redirectWithSuccess(redirectAttributes, AdminConstants.S_MENU_SAVED);
    }

    @PostMapping("/{id}/toggle-status")
    public String toggleStatus(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        menuAdminService.toggleActive(id);
        return redirectWithSuccess(redirectAttributes, AdminConstants.S_MENU_SAVED);
    }

    @PostMapping("/{id}/move")
    public String move(@PathVariable Integer id, @RequestParam String direction,
                       RedirectAttributes redirectAttributes) {
        menuAdminService.move(id, direction);
        return redirectWithSuccess(redirectAttributes, AdminConstants.S_MENU_REORDERED);
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Integer id, @RequestParam(required = false) String mode,
                         RedirectAttributes redirectAttributes) {
        try {
            menuAdminService.delete(id, mode);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND) {
                throw ex;
            }
            redirectAttributes.addFlashAttribute(
                    CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(ex.getErrorCode(), ex.getArgs()));
            return REDIRECT_MENU_LIST;
        }
        return redirectWithSuccess(redirectAttributes, AdminConstants.S_MENU_DELETED);
    }

    private String showForm(MenuItemSaveRequest form, Model model) {
        model.addAttribute("parentOptions", menuAdminService.getParentOptions(form.getId()));
        model.addAttribute("categoryOptions", menuAdminService.getCategoryOptions());
        model.addAttribute("articleOptions", menuAdminService.getArticleOptions(form.getArticleId()));
        model.addAttribute("internalPages", CommonConstants.MENU_INTERNAL_PAGES);
        model.addAttribute("linkTypes", CommonConstants.MENU_LINK_TYPES);
        return VIEW_MENU_FORM;
    }

    private void rejectField(BindingResult bindingResult, String errorCode, String message, MenuItemSaveRequest form) {
        String field = null;
        if (AdminConstants.E_MENU_PARENT_INVALID.equals(errorCode)
                || AdminConstants.E_MENU_DEPTH_EXCEEDED.equals(errorCode)) {
            field = "parentId";
        } else if (AdminConstants.E_MENU_URL_INVALID.equals(errorCode)
                || AdminConstants.E_MENU_TARGET_REQUIRED.equals(errorCode)
                || AdminConstants.E_MENU_TARGET_NOT_FOUND.equals(errorCode)
                || CommonConstants.E_INVALID_LENGTH.equals(errorCode)) {
            field = form.getLinkType() == null ? null : TARGET_FIELDS.get(form.getLinkType());
        }
        if (field == null) {
            bindingResult.reject(errorCode, message);
        } else {
            bindingResult.rejectValue(field, errorCode, message);
        }
    }

    private String redirectWithSuccess(RedirectAttributes redirectAttributes, String code) {
        redirectAttributes.addFlashAttribute(CommonConstants.FLASH_SUCCESS_MESSAGE, resolveMessage(code));
        return REDIRECT_MENU_LIST;
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
