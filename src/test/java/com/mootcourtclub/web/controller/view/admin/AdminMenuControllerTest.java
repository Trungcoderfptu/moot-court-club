package com.mootcourtclub.web.controller.view.admin;

import com.mootcourtclub.web.config.MessageConfig;
import com.mootcourtclub.web.config.SecurityConfig;
import com.mootcourtclub.web.dto.admin.MenuItemAdminResponse;
import com.mootcourtclub.web.dto.admin.MenuItemSaveRequest;
import com.mootcourtclub.web.dto.admin.MenuOptionResponse;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.service.admin.MenuAdminService;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminMenuController.class)
@Import({SecurityConfig.class, MessageConfig.class})
class AdminMenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MenuAdminService menuAdminService;

    private MenuItemAdminResponse row(int id, String title, int level, int children) {
        return MenuItemAdminResponse.builder().id(id).title(title).linkType("GROUP_ONLY").level(level)
                .displayOrder(1).active(true).childCount(children).build();
    }

    @Test
    void list_requiresLogin() throws Exception {
        mockMvc.perform(get("/admin/menus"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/login"));
    }

    @Test
    void list_showsTreeWithEscapedTitlesAndBranchDeleteDialog() throws Exception {
        when(menuAdminService.getMenuList()).thenReturn(List.of(
                row(1, "<script>alert(1)</script>", 1, 2), row(2, "Mục lá", 2, 0)));

        Document html = Jsoup.parse(mockMvc.perform(get("/admin/menus").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/menu_list"))
                .andReturn().getResponse().getContentAsString());

        assertEquals("<script>alert(1)</script>", html.selectFirst(".menu-table__title strong").text());
        assertEquals("/admin/menus/1/delete", html.selectFirst("[data-delete-branch]").attr("data-action"));
        assertEquals(2, html.select("#menu-delete-dialog input[name=mode]").size());
        assertEquals(1, html.select("#menu-delete-dialog input[name=_csrf]").size());
        assertEquals("Chỉ làm mục nhóm mở nhánh con", html.selectFirst(".menu-table .cell-stack span").text());
    }

    @Test
    void createForm_loadsOptions() throws Exception {
        when(menuAdminService.getParentOptions(null)).thenReturn(List.of(new MenuOptionResponse(1, "Giới thiệu", 1)));

        mockMvc.perform(get("/admin/menus/create").param("parentId", "1").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/menu_form"))
                .andExpect(model().attributeExists("menuForm", "parentOptions", "categoryOptions", "articleOptions",
                        "internalPages", "linkTypes"));
    }

    @Test
    void save_whenValid_redirectsWithSuccess() throws Exception {
        mockMvc.perform(post("/admin/menus/save").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("title", "Mục mới").param("linkType", "GROUP_ONLY").param("parentId", ""))
                .andExpect(redirectedUrl("/admin/menus"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_SUCCESS_MESSAGE));
    }

    @Test
    void save_withoutTitle_showsVietnameseFieldError() throws Exception {
        Document html = Jsoup.parse(mockMvc.perform(post("/admin/menus/save").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("title", " ").param("linkType", "GROUP_ONLY"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/menu_form"))
                .andReturn().getResponse().getContentAsString());

        assertEquals("Vui lòng nhập tên hiển thị.", html.selectFirst("#menu-title ~ .field-error").text());
        verify(menuAdminService, never()).save(any(MenuItemSaveRequest.class));
    }

    @Test
    void save_unsafeUrl_marksCustomUrlField() throws Exception {
        doThrow(new AppException(AdminConstants.E_MENU_URL_INVALID, HttpStatus.BAD_REQUEST))
                .when(menuAdminService).save(any(MenuItemSaveRequest.class));

        mockMvc.perform(post("/admin/menus/save").with(user("admin").roles("ADMIN")).with(csrf())
                        .param("title", "Xấu").param("linkType", "CUSTOM_URL").param("customUrl", "javascript:alert(1)"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("menuForm", "customUrl"));
    }

    @Test
    void save_withoutCsrf_isForbidden() throws Exception {
        mockMvc.perform(post("/admin/menus/save").with(user("admin").roles("ADMIN"))
                        .param("title", "Mục").param("linkType", "GROUP_ONLY"))
                .andExpect(status().isForbidden());
    }

    @Test
    void delete_withoutRequiredMode_redirectsWithError() throws Exception {
        doThrow(new AppException(AdminConstants.E_MENU_DELETE_MODE_REQUIRED, HttpStatus.CONFLICT))
                .when(menuAdminService).delete(1, null);

        mockMvc.perform(post("/admin/menus/1/delete").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/menus"))
                .andExpect(flash().attributeExists(CommonConstants.FLASH_ERROR_MESSAGE));
    }

    @Test
    void moveAndToggle_redirectWithSuccess() throws Exception {
        mockMvc.perform(post("/admin/menus/2/move").param("direction", "up")
                        .with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/menus"));
        mockMvc.perform(post("/admin/menus/2/toggle-status").with(user("admin").roles("ADMIN")).with(csrf()))
                .andExpect(redirectedUrl("/admin/menus"));

        verify(menuAdminService).move(2, "up");
        verify(menuAdminService).toggleActive(2);
    }
}
