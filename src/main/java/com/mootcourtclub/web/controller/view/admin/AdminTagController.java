package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.dto.admin.TagSaveRequest;
import com.mootcourtclub.web.service.admin.TagService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;

@Controller
@RequestMapping("/admin/tags")
@RequiredArgsConstructor
public class AdminTagController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_TAG_LIST = "admin/tag_list";

    private final TagService tagService;
    private final MessageSource messageSource;

    @GetMapping
    public String listTags(
            @RequestParam(value = "editId", required = false) Integer editId,
            Model model
    ) {
        model.addAttribute("tags", tagService.getAllTags());
        if (!model.containsAttribute("tagForm")) {
            TagSaveRequest form = editId != null
                    ? tagService.getTagFormById(editId)
                    : new TagSaveRequest();
            model.addAttribute("tagForm", form);
        }
        return VIEW_TAG_LIST;
    }

    @PostMapping("/save")
    public String saveTag(
            @Valid @ModelAttribute("tagForm") TagSaveRequest tagForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("tags", tagService.getAllTags());
            return VIEW_TAG_LIST;
        }

        tagService.saveTag(tagForm);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_TAG_SAVED)
        );
        return "redirect:/admin/tags";
    }

    @PostMapping("/{id}/delete")
    public String deleteTag(@PathVariable Integer id, RedirectAttributes redirectAttributes) {
        tagService.deleteTag(id);
        redirectAttributes.addFlashAttribute(
                CommonConstants.FLASH_SUCCESS_MESSAGE,
                resolveMessage(AdminConstants.S_TAG_DELETED)
        );
        return "redirect:/admin/tags";
    }

    private String resolveMessage(String code) {
        return messageSource.getMessage(code, null, code, DEFAULT_LOCALE);
    }
}
