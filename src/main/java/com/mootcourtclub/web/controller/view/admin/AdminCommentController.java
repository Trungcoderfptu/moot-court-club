package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.AdminCommentResponse;
import com.mootcourtclub.web.entity.CommentStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.CommentAdminService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.FlashMessageUtil;
import com.mootcourtclub.web.util.PageIndexUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.OptionalInt;

@Controller
@RequestMapping("/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_COMMENT_LIST = "admin/comment_list";

    private final CommentAdminService commentAdminService;
    private final MessageSource messageSource;

    @GetMapping
    public String listComments(
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "page", defaultValue = "0") int page,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Page<AdminCommentResponse> commentPage = commentAdminService.getCommentPage(
                status,
                page,
                AdminConstants.DEFAULT_ADMIN_PAGE_SIZE
        );
        OptionalInt validPage = PageIndexUtil.redirectIndex(page, commentPage.getTotalPages());
        if (validPage.isPresent()) {
            preserveFilterAttributes(redirectAttributes, status, validPage.getAsInt());
            FlashMessageUtil.carryOver(model, redirectAttributes);
            return "redirect:/admin/comments";
        }

        model.addAttribute("commentPage", commentPage);
        model.addAttribute("statuses", CommentStatus.values());
        model.addAttribute("selectedStatus", commentAdminService.normalizeFilterStatus(status));
        return VIEW_COMMENT_LIST;
    }

    @PostMapping("/{id}/approve")
    public String approveComment(
            @PathVariable Integer id,
            @RequestParam(value = "filterStatus", required = false) String filterStatus,
            @RequestParam(value = "filterPage", required = false) Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        return executeModerationAction(
                () -> commentAdminService.approveComment(id),
                AdminConstants.S_COMMENT_APPROVED,
                filterStatus,
                filterPage,
                redirectAttributes
        );
    }

    @PostMapping("/{id}/hide")
    public String hideComment(
            @PathVariable Integer id,
            @RequestParam(value = "filterStatus", required = false) String filterStatus,
            @RequestParam(value = "filterPage", required = false) Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        return executeModerationAction(
                () -> commentAdminService.hideComment(id),
                AdminConstants.S_COMMENT_HIDDEN,
                filterStatus,
                filterPage,
                redirectAttributes
        );
    }

    @PostMapping("/{id}/delete")
    public String deleteComment(
            @PathVariable Integer id,
            @RequestParam(value = "filterStatus", required = false) String filterStatus,
            @RequestParam(value = "filterPage", required = false) Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        return executeModerationAction(
                () -> commentAdminService.deleteComment(id),
                AdminConstants.S_COMMENT_DELETED,
                filterStatus,
                filterPage,
                redirectAttributes
        );
    }

    private String executeModerationAction(
            Runnable action,
            String successCode,
            String filterStatus,
            Integer filterPage,
            RedirectAttributes redirectAttributes
    ) {
        try {
            action.run();
            redirectAttributes.addFlashAttribute(
                    CommonConstants.FLASH_SUCCESS_MESSAGE,
                    resolveMessage(successCode)
            );
        } catch (AppException ex) {
            redirectAttributes.addFlashAttribute(
                    CommonConstants.FLASH_ERROR_MESSAGE,
                    resolveMessage(ex.getErrorCode(), ex.getArgs())
            );
        }
        preserveFilterAttributes(redirectAttributes, filterStatus, filterPage);
        return "redirect:/admin/comments";
    }

    private void preserveFilterAttributes(
            RedirectAttributes redirectAttributes,
            String status,
            Integer page
    ) {
        if (status != null && !status.trim().isEmpty()) {
            redirectAttributes.addAttribute("status", status.trim());
        }
        if (page != null && page > 0) {
            redirectAttributes.addAttribute("page", page);
        }
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
