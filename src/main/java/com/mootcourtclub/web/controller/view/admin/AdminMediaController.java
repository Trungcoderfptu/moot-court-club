package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.MediaFileResponse;
import com.mootcourtclub.web.service.admin.MediaService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.FlashMessageUtil;
import com.mootcourtclub.web.util.PageIndexUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.OptionalInt;

@Controller
@RequestMapping("/admin/media")
@RequiredArgsConstructor
public class AdminMediaController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String DEFAULT_MEDIA_SUBFOLDER = "media";

    private final MediaService mediaService;
    private final MessageSource messageSource;

    @GetMapping
    public String listMedia(
            @RequestParam(defaultValue = "0") int page,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Page<MediaFileResponse> mediaPage = mediaService.getMediaPage(page, AdminConstants.MEDIA_PAGE_SIZE);
        OptionalInt validPage = PageIndexUtil.redirectIndex(page, mediaPage.getTotalPages());
        if (validPage.isPresent()) {
            if (validPage.getAsInt() > 0) {
                redirectAttributes.addAttribute("page", validPage.getAsInt());
            }
            FlashMessageUtil.carryOver(model, redirectAttributes);
            return "redirect:/admin/media";
        }
        model.addAttribute("mediaPage", mediaPage);
        return "admin/media_list";
    }

    @PostMapping("/upload")
    public String uploadMedia(
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes
    ) {
        mediaService.uploadMedia(file, DEFAULT_MEDIA_SUBFOLDER, authentication.getName());
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_MEDIA_UPLOADED)
        );
        return "redirect:/admin/media";
    }

    @PostMapping("/{id}/delete")
    public String deleteMedia(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        mediaService.deleteMedia(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_MEDIA_DELETED)
        );
        return "redirect:/admin/media";
    }

    private String resolveMessage(String code) {
        return messageSource.getMessage(code, null, code, DEFAULT_LOCALE);
    }
}
