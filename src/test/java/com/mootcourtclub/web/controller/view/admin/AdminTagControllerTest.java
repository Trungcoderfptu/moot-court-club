package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.TagAdminResponse;
import com.mootcourtclub.web.dto.admin.TagSaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.TagService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminTagController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminTagControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TagService tagService;

    @Test
    void listSaveAndDeleteTag_shouldWorkWithAuthAndPrg() throws Exception {
        TagAdminResponse tag = TagAdminResponse.builder().id(1).name("Moot Court").slug("moot-court").build();
        when(tagService.getAllTags()).thenReturn(List.of(tag));

        mockMvc.perform(get("/admin/tags").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/tag_list"))
                .andExpect(content().string(containsString("moot-court")));

        when(tagService.saveTag(any(TagSaveRequest.class))).thenReturn(tag);

        mockMvc.perform(post("/admin/tags/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "Moot Court"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/tags"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        mockMvc.perform(post("/admin/tags/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/tags"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(tagService).deleteTag(1);
    }

    @Test
    void saveTag_shouldPreserveInputsAndMarkSlugWhenDuplicateSlugThrown() throws Exception {
        when(tagService.getAllTags()).thenReturn(List.of());
        when(tagService.saveTag(any(TagSaveRequest.class)))
                .thenThrow(new AppException(AdminConstants.E_TAG_SLUG_EXISTS, HttpStatus.CONFLICT));

        mockMvc.perform(post("/admin/tags/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "Thẻ giữ lại")
                        .param("slug", "the-trung"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/tag_list"))
                .andExpect(model().attributeHasFieldErrors("tagForm", "slug"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(model().attribute("tagForm", hasProperty("name", is("Thẻ giữ lại"))))
                .andExpect(content().string(containsString("the-trung")));
    }
}
