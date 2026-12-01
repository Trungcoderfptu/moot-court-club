package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.CategorySaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.CategoryService;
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

@Controller
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
public class AdminCategoryController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_CATEGORY_LIST = "admin/category_list";

    private final CategoryService categoryService;
    private final MessageSource messageSource;

    @GetMapping
    public String listCategories(
            @RequestParam(value = "editId", required = false) Integer editId,
            Model model
    ) {
        model.addAttribute("categories", categoryService.getAllCategories());
        if (!model.containsAttribute("categoryForm")) {
            CategorySaveRequest form = editId != null
                    ? categoryService.getCategoryFormById(editId)
                    : new CategorySaveRequest();
            model.addAttribute("categoryForm", form);
        }
        return VIEW_CATEGORY_LIST;
    }

    @PostMapping("/save")
    public String saveCategory(
            @Valid @ModelAttribute("categoryForm") CategorySaveRequest categoryForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
            model.addAttribute("categories", categoryService.getAllCategories());
            return VIEW_CATEGORY_LIST;
        }

        try {
            categoryService.saveCategory(categoryForm);
        } catch (AppException ex) {
            if (ex.getHttpStatus() == HttpStatus.NOT_FOUND
                    && AdminConstants.E_CATEGORY_NOT_FOUND.equals(ex.getErrorCode())) {
                throw ex;
            }
            String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
            String field = CommonConstants.E_REQUIRED_FIELD.equals(ex.getErrorCode()) ? "name" : "slug";
            bindingResult.rejectValue(field, ex.getErrorCode(), resolvedMessage);
            model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, resolvedMessage);
            model.addAttribute("categories", categoryService.getAllCategories());
            return VIEW_CATEGORY_LIST;
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_CATEGORY_SAVED)
        );
        return "redirect:/admin/categories";
    }

    @PostMapping("/{id}/delete")
    public String deleteCategory(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        categoryService.deleteCategory(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_CATEGORY_DELETED)
        );
        return "redirect:/admin/categories";
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
