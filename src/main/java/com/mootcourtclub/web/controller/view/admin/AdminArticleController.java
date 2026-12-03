package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.AdminArticleRowResponse;
import com.mootcourtclub.web.dto.admin.ArticleSaveRequest;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ArticleAdminService;
import com.mootcourtclub.web.service.admin.CategoryService;
import com.mootcourtclub.web.service.admin.TagService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.FlashMessageUtil;
import com.mootcourtclub.web.util.PageIndexUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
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
import java.util.OptionalInt;
import java.util.Map;

@Controller
@RequestMapping("/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_ARTICLE_LIST = "admin/article_list";
    private static final String VIEW_ARTICLE_FORM = "admin/article_form";
    private static final Map<String, String> APP_ERROR_FIELD_MAP = Map.of(
            CommonConstants.E_REQUIRED_FIELD, "content",
            AdminConstants.E_ARTICLE_SLUG_EXISTS, "slug",
            CommonConstants.E_VALIDATION_FAILED, "slug",
            CommonConstants.E_INVALID_LENGTH, "slug",
            CommonConstants.E_INVALID_URL, "thumbnailUrl",
            AdminConstants.E_CATEGORY_NOT_FOUND, "categoryId",
            AdminConstants.E_TAG_NOT_FOUND, "tagIds",
            AdminConstants.E_INVALID_ARTICLE_STATUS, "status"
    );

    private final ArticleAdminService articleAdminService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final MessageSource messageSource;

    @GetMapping
    public String listArticles(
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Page<AdminArticleRowResponse> articlePage = articleAdminService.getArticlePage(
                categoryId,
                status,
                keyword,
                page,
                AdminConstants.DEFAULT_ADMIN_PAGE_SIZE
        );
        OptionalInt validPage = PageIndexUtil.redirectIndex(page, articlePage.getTotalPages());
        if (validPage.isPresent()) {
            preserveFilterAttributes(redirectAttributes, categoryId, status, keyword, validPage.getAsInt());
            FlashMessageUtil.carryOver(model, redirectAttributes);
            return "redirect:/admin/articles";
        }

        model.addAttribute("articlePage", articlePage);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("statuses", ArticleStatus.values());
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("selectedStatus", status != null && !status.isBlank() ? status.trim().toUpperCase(Locale.ROOT) : "");
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        return VIEW_ARTICLE_LIST;
    }

    @GetMapping("/create")
    public String createArticleForm(Model model) {
        if (!model.containsAttribute("articleForm")) {
            model.addAttribute("articleForm", new ArticleSaveRequest());
        }
        populateFormOptions(model);
        return VIEW_ARTICLE_FORM;
    }

    @PostMapping("/create")
    public String handleCreateArticle(
            @Valid @ModelAttribute("articleForm") ArticleSaveRequest articleForm,
            BindingResult bindingResult,
            Authentication authentication,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return renderFormWithValidationError(model, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
        }

        try {
            articleAdminService.createArticle(articleForm, authentication.getName());
        } catch (AppException ex) {
            return handleSaveAppException(ex, bindingResult, model);
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ARTICLE_CREATED)
        );
        return "redirect:/admin/articles";
    }

    @GetMapping("/{id}/edit")
    public String editArticleForm(@PathVariable Integer id, Model model) {
        if (!model.containsAttribute("articleForm")) {
            model.addAttribute("articleForm", articleAdminService.getArticleFormById(id));
        }
        populateFormOptions(model);
        return VIEW_ARTICLE_FORM;
    }

    @PostMapping("/{id}/edit")
    public String handleEditArticle(
            @PathVariable Integer id,
            @Valid @ModelAttribute("articleForm") ArticleSaveRequest articleForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        articleForm.setId(id);
        if (bindingResult.hasErrors()) {
            return renderFormWithValidationError(model, resolveMessage(CommonConstants.E_VALIDATION_FAILED));
        }

        try {
            articleAdminService.updateArticle(id, articleForm);
        } catch (AppException ex) {
            return handleSaveAppException(ex, bindingResult, model);
        }

        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ARTICLE_UPDATED)
        );
        return "redirect:/admin/articles";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(
            @PathVariable Integer id,
            @RequestParam("status") String targetStatus,
            @RequestParam(value = "filterCategoryId", required = false) Integer filterCategoryId,
            @RequestParam(value = "filterStatus", required = false) String filterStatus,
            @RequestParam(value = "filterKeyword", required = false) String filterKeyword,
            @RequestParam(value = "filterPage", required = false) Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        articleAdminService.changeStatus(id, targetStatus);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ARTICLE_STATUS_CHANGED)
        );
        preserveFilterAttributes(redirectAttributes, filterCategoryId, filterStatus, filterKeyword, filterPage);
        return "redirect:/admin/articles";
    }

    @PostMapping("/{id}/delete")
    public String deleteArticle(
            @PathVariable Integer id,
            @RequestParam(value = "filterCategoryId", required = false) Integer filterCategoryId,
            @RequestParam(value = "filterStatus", required = false) String filterStatus,
            @RequestParam(value = "filterKeyword", required = false) String filterKeyword,
            @RequestParam(value = "filterPage", required = false) Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        articleAdminService.deleteArticle(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_ARTICLE_DELETED)
        );
        preserveFilterAttributes(redirectAttributes, filterCategoryId, filterStatus, filterKeyword, filterPage);
        return "redirect:/admin/articles";
    }

    private void populateFormOptions(Model model) {
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("tags", tagService.getAllTags());
        model.addAttribute("statuses", ArticleStatus.values());
        model.addAttribute("useQuillEditor", true);
    }

    private void preserveFilterAttributes(
            RedirectAttributes redirectAttributes,
            Integer categoryId,
            String status,
            String keyword,
            Integer page
    ) {
        if (categoryId != null) {
            redirectAttributes.addAttribute("categoryId", categoryId);
        }
        if (status != null && !status.trim().isEmpty()) {
            redirectAttributes.addAttribute("status", status.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            redirectAttributes.addAttribute("keyword", keyword.trim());
        }
        if (page != null && page > 0) {
            redirectAttributes.addAttribute("page", page);
        }
    }

    private String handleSaveAppException(AppException ex, BindingResult bindingResult, Model model) {
        if (ex.getHttpStatus() == HttpStatus.NOT_FOUND
                && AdminConstants.E_ARTICLE_NOT_FOUND.equals(ex.getErrorCode())) {
            throw ex;
        }
        String resolvedMessage = resolveMessage(ex.getErrorCode(), ex.getArgs());
        String targetField = APP_ERROR_FIELD_MAP.get(ex.getErrorCode());
        if (targetField != null) {
            bindingResult.rejectValue(targetField, ex.getErrorCode(), resolvedMessage);
        } else {
            bindingResult.reject(ex.getErrorCode(), resolvedMessage);
        }
        return renderFormWithValidationError(model, resolvedMessage);
    }

    private String renderFormWithValidationError(Model model, String errorMessage) {
        model.addAttribute(CommonConstants.FLASH_ERROR_MESSAGE, errorMessage);
        populateFormOptions(model);
        return VIEW_ARTICLE_FORM;
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
