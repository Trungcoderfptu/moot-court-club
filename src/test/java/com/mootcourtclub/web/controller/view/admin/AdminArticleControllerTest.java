package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.AdminArticleRowResponse;
import com.mootcourtclub.web.dto.admin.ArticleSaveRequest;
import com.mootcourtclub.web.dto.admin.CategoryAdminResponse;
import com.mootcourtclub.web.dto.admin.TagAdminResponse;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.ArticleAdminService;
import com.mootcourtclub.web.service.admin.CategoryService;
import com.mootcourtclub.web.service.admin.TagService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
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

@WebMvcTest(AdminArticleController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MessageSource messageSource;

    @MockitoBean
    private ArticleAdminService articleAdminService;

    @MockitoBean
    private CategoryService categoryService;

    @MockitoBean
    private TagService tagService;

    @Test
    void listArticles_shouldRequireAdminAndRenderCleanHtmlWithDataConfirm() throws Exception {
        mockMvc.perform(get("/admin/articles"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));

        AdminArticleRowResponse row = AdminArticleRowResponse.builder()
                .id(1)
                .title("Tổng quan Moot Court")
                .slug("tong-quan-moot-court")
                .categoryName("Kỹ năng")
                .authorName("Admin")
                .status(ArticleStatus.DRAFT)
                .isFeatured(false)
                .viewCount(0)
                .createdAt(LocalDateTime.now())
                .build();

        when(articleAdminService.getArticlePage(null, null, null, 0, AdminConstants.DEFAULT_ADMIN_PAGE_SIZE))
                .thenReturn(new PageImpl<>(List.of(row), PageRequest.of(0, 10), 1));
        when(categoryService.getAllCategories())
                .thenReturn(List.of(CategoryAdminResponse.builder().id(1).name("Kỹ năng").slug("ky-nang").build()));

        mockMvc.perform(get("/admin/articles").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_list"))
                .andExpect(content().string(containsString("tong-quan-moot-court")))
                .andExpect(content().string(containsString("data-confirm=")))
                .andExpect(content().string(not(containsString("onclick="))))
                .andExpect(content().string(not(containsString("style="))));
    }

    @Test
    void createAndEditArticleForms_shouldRenderQuillAndSaveWithPrg() throws Exception {
        when(categoryService.getAllCategories())
                .thenReturn(List.of(CategoryAdminResponse.builder().id(1).name("Kỹ năng").slug("ky-nang").build()));
        when(tagService.getAllTags())
                .thenReturn(List.of(TagAdminResponse.builder().id(1).name("Moot").slug("moot").build()));

        mockMvc.perform(get("/admin/articles/create").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(content().string(containsString("quill-editor")))
                .andExpect(content().string(containsString("admin-article-form.js")))
                .andExpect(content().string(containsString("media-picker-dialog")))
                .andExpect(content().string(not(containsString("onclick="))))
                .andExpect(content().string(not(containsString("style="))));

        when(articleAdminService.createArticle(any(ArticleSaveRequest.class), eq("admin"))).thenReturn(15);

        mockMvc.perform(post("/admin/articles/create")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Bài viết mới")
                        .param("content", "<p>Nội dung hợp lệ</p>")
                        .param("categoryId", "1")
                        .param("status", "DRAFT"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        ArticleSaveRequest editForm = ArticleSaveRequest.builder()
                .id(15)
                .title("Bài viết mới")
                .slug("bai-viet-moi")
                .content("<p>Nội dung hợp lệ</p>")
                .categoryId(1)
                .tagIds(List.of(1))
                .status("DRAFT")
                .build();
        when(articleAdminService.getArticleFormById(15)).thenReturn(editForm);

        mockMvc.perform(get("/admin/articles/15/edit").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(content().string(containsString("/admin/articles/15/edit")));

        mockMvc.perform(post("/admin/articles/15/edit")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Bài viết đã sửa")
                        .param("content", "<p>Đã cập nhật</p>")
                        .param("categoryId", "1")
                        .param("status", "PUBLISHED"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(articleAdminService).updateArticle(eq(15), any(ArticleSaveRequest.class));
    }

    @Test
    void createArticleSubmit_shouldReturnFormWithPreservedInputOnValidationErrors() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(tagService.getAllTags()).thenReturn(List.of());

        mockMvc.perform(post("/admin/articles/create")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "  ")
                        .param("slug", "preserved-slug-value")
                        .param("summary", "Tóm tắt giữ lại")
                        .param("content", "<p>Nội dung</p>")
                        .param("status", "DRAFT"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(model().attributeHasFieldErrors("articleForm", "title", "categoryId"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(model().attribute("articleForm", hasProperty("summary", is("Tóm tắt giữ lại"))))
                .andExpect(content().string(containsString("is-invalid")))
                .andExpect(content().string(containsString("preserved-slug-value")))
                .andExpect(content().string(containsString("T&oacute;m")));

        verify(articleAdminService, never()).createArticle(any(), any());
    }

    @Test
    void createArticleSubmit_shouldPreserveInputsAndMarkContentWhenEmptyQuillTriggersAppException() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(tagService.getAllTags()).thenReturn(List.of());
        when(articleAdminService.createArticle(any(ArticleSaveRequest.class), eq("admin")))
                .thenThrow(new AppException(CommonConstants.E_REQUIRED_FIELD, HttpStatus.BAD_REQUEST));

        mockMvc.perform(post("/admin/articles/create")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Tiêu đề đã nhập")
                        .param("slug", "tieu-de-da-nhap")
                        .param("categoryId", "2")
                        .param("tagIds", "1", "3")
                        .param("summary", "Tóm tắt vẫn giữ")
                        .param("thumbnailUrl", "/uploads/articles/thumb.jpg")
                        .param("content", "<p><br></p>")
                        .param("status", "PUBLISHED")
                        .param("isFeatured", "true")
                        .param("metaDescription", "SEO desc kept"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(model().attributeHasFieldErrors("articleForm", "content"))
                .andExpect(model().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE))
                .andExpect(model().attribute("articleForm", hasProperty("title", is("Tiêu đề đã nhập"))))
                .andExpect(model().attribute("articleForm", hasProperty("slug", is("tieu-de-da-nhap"))))
                .andExpect(model().attribute("articleForm", hasProperty("categoryId", is(2))))
                .andExpect(model().attribute("articleForm", hasProperty("tagIds", is(List.of(1, 3)))))
                .andExpect(model().attribute("articleForm", hasProperty("thumbnailUrl", is("/uploads/articles/thumb.jpg"))))
                .andExpect(model().attribute("articleForm", hasProperty("isFeatured", is(true))))
                .andExpect(model().attribute("articleForm", hasProperty("metaDescription", is("SEO desc kept"))))
                .andExpect(content().string(containsString("tieu-de-da-nhap")))
                .andExpect(content().string(containsString("SEO desc kept")));
    }

    @Test
    void editArticleSubmit_shouldPreserveInputsOnSlugConflictAndInvalidUrl() throws Exception {
        when(categoryService.getAllCategories()).thenReturn(List.of());
        when(tagService.getAllTags()).thenReturn(List.of());
        doThrow(new AppException(AdminConstants.E_ARTICLE_SLUG_EXISTS, HttpStatus.CONFLICT))
                .when(articleAdminService).updateArticle(eq(15), any(ArticleSaveRequest.class));

        mockMvc.perform(post("/admin/articles/15/edit")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Bài sửa giữ lại")
                        .param("slug", "trung-slug")
                        .param("categoryId", "1")
                        .param("content", "<p>Nội dung sửa</p>")
                        .param("status", "DRAFT"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(model().attributeHasFieldErrors("articleForm", "slug"))
                .andExpect(model().attribute("articleForm", hasProperty("id", is(15))))
                .andExpect(model().attribute("articleForm", hasProperty("title", is("Bài sửa giữ lại"))))
                .andExpect(content().string(containsString("trung-slug")));

        doThrow(new AppException(CommonConstants.E_INVALID_URL, HttpStatus.BAD_REQUEST))
                .when(articleAdminService).updateArticle(eq(15), any(ArticleSaveRequest.class));

        mockMvc.perform(post("/admin/articles/15/edit")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("title", "Bài sửa giữ URL lỗi")
                        .param("thumbnailUrl", "javascript:alert(1)")
                        .param("categoryId", "1")
                        .param("content", "<p>Nội dung sửa</p>")
                        .param("status", "DRAFT"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/article_form"))
                .andExpect(model().attributeHasFieldErrors("articleForm", "thumbnailUrl"))
                .andExpect(model().attribute("articleForm", hasProperty("title", is("Bài sửa giữ URL lỗi"))));

        doThrow(new AppException(AdminConstants.E_ARTICLE_NOT_FOUND, HttpStatus.NOT_FOUND))
                .when(articleAdminService).updateArticle(eq(999), any(ArticleSaveRequest.class));

        AdminArticleController controller = new AdminArticleController(
                articleAdminService, categoryService, tagService, messageSource);
        ArticleSaveRequest missingForm = ArticleSaveRequest.builder()
                .title("Hợp lệ")
                .content("<p>Hợp lệ</p>")
                .categoryId(1)
                .status("DRAFT")
                .build();
        AppException notFound = assertThrows(AppException.class, () -> controller.handleEditArticle(
                999,
                missingForm,
                new BeanPropertyBindingResult(missingForm, "articleForm"),
                new ExtendedModelMap(),
                new RedirectAttributesModelMap()));
        assertEquals(AdminConstants.E_ARTICLE_NOT_FOUND, notFound.getErrorCode());
    }

    @Test
    void changeStatusAndDelete_shouldFollowPrgAndPreserveQueryFilters() throws Exception {
        doNothing().when(articleAdminService).changeStatus(5, "PUBLISHED");

        mockMvc.perform(post("/admin/articles/5/status")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("status", "PUBLISHED")
                        .param("filterCategoryId", "2")
                        .param("filterStatus", "DRAFT")
                        .param("filterKeyword", "moot")
                        .param("filterPage", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles?categoryId=2&status=DRAFT&keyword=moot&page=1"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        doNothing().when(articleAdminService).deleteArticle(5);

        mockMvc.perform(post("/admin/articles/5/delete")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .param("filterCategoryId", "2")
                        .param("filterStatus", "DRAFT")
                        .param("filterKeyword", "moot")
                        .param("filterPage", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles?categoryId=2&status=DRAFT&keyword=moot&page=1"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));

        verify(articleAdminService).changeStatus(5, "PUBLISHED");
        verify(articleAdminService).deleteArticle(5);
    }

    @Test
    void changeStatus_shouldFlashErrorOnInvalidStatusAndRejectMissingCsrf() throws Exception {
        doThrow(new AppException(AdminConstants.E_INVALID_ARTICLE_STATUS))
                .when(articleAdminService).changeStatus(5, "BAD");

        mockMvc.perform(post("/admin/articles/5/status")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .header("Referer", "/admin/articles?status=DRAFT")
                        .param("status", "BAD"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/articles?status=DRAFT"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));

        mockMvc.perform(post("/admin/articles/5/delete").with(user("admin").roles("ADMIN")))
                .andExpect(status().isForbidden());
    }
    @Test
    void listArticles_pageOutOfRange_shouldRedirectKeepingFiltersAndFlash() throws Exception {
        when(articleAdminService.getArticlePage(any(), any(), any(), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(98, 10), 25));

        mockMvc.perform(get("/admin/articles").with(user("admin").roles("ADMIN"))
                        .param("categoryId", "1").param("status", "DRAFT").param("keyword", "moot").param("page", "99")
                        .flashAttr(CommonConstants.FLASH_SUCCESS_MESSAGE, "Đã xóa bài viết."))
                .andExpect(redirectedUrl("/admin/articles?categoryId=1&status=DRAFT&keyword=moot&page=2"))
                .andExpect(flash().attribute(CommonConstants.FLASH_SUCCESS_MESSAGE, "Đã xóa bài viết."));
        mockMvc.perform(get("/admin/articles").with(user("admin").roles("ADMIN")).param("page", "-3"))
                .andExpect(redirectedUrl("/admin/articles"));
    }
}
