package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.CategoryAdminResponse;
import com.mootcourtclub.web.dto.admin.CategorySaveRequest;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.CategoryService;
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
import static org.mockito.Mockito.doThrow;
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

@WebMvcTest(AdminCategoryController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminCategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void listAndSaveCategory_shouldWorkWithAuthAndPrg() throws Exception {
        CategoryAdminResponse cat = CategoryAdminResponse.builder()
                .id(1).name("Kỹ năng").slug("ky-nang").displayOrder(1).build();
        when(categoryService.getAllCategories()).thenReturn(List.of(cat));

        mockMvc.perform(get("/admin/categories").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category_list"))
                .andExpect(content().string(containsString("ky-nang")));

        when(categoryService.saveCategory(any(CategorySaveRequest.class))).thenReturn(cat);

        mockMvc.perform(post("/admin/categories/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "Kỹ năng")
                        .param("displayOrder", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));
    }

    @Test
    void saveCategory_shouldReturnViewOnValidationErrorsAndDeleteShouldFlashErrorOnBr02() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());

        mockMvc.perform(post("/admin/categories/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "  ")
                        .param("displayOrder", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category_list"))
                .andExpect(model().attributeHasFieldErrors("categoryForm", "name"));

        doThrow(new AppException(AdminConstants.E_CATEGORY_HAS_ARTICLES, HttpStatus.CONFLICT))
                .when(categoryService).deleteCategory(1);

        mockMvc.perform(post("/admin/categories/1/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .header("Referer", "/admin/categories"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/categories"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));
    }

    @Test
    void saveCategory_shouldPreserveInputsAndMarkSlugWhenDuplicateSlugThrown() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(categoryService.saveCategory(any(CategorySaveRequest.class)))
                .thenThrow(new AppException(AdminConstants.E_CATEGORY_SLUG_EXISTS, HttpStatus.CONFLICT));

        mockMvc.perform(post("/admin/categories/save")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("name", "Danh mục giữ lại")
                        .param("slug", "trung-slug")
                        .param("description", "Mô tả giữ lại")
                        .param("displayOrder", "5"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/category_list"))
                .andExpect(model().attributeHasFieldErrors("categoryForm", "slug"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(model().attribute("categoryForm", hasProperty("name", is("Danh mục giữ lại"))))
                .andExpect(model().attribute("categoryForm", hasProperty("displayOrder", is(5))))
                .andExpect(content().string(containsString("trung-slug")));
    }
}
