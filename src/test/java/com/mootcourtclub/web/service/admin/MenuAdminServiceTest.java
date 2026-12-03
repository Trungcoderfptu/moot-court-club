package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.MenuItemSaveRequest;
import com.mootcourtclub.web.dto.admin.MenuOptionResponse;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.MenuItemRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.service.MenuLinkResolver;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static com.mootcourtclub.web.service.MenuTestData.group;
import static com.mootcourtclub.web.service.MenuTestData.page;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MenuAdminServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    private MenuAdminService service;

    private MenuItem about;
    private MenuItem board;
    private MenuItem list;
    private MenuItem contact;

    @BeforeEach
    void setUp() {
        service = new MenuAdminService(menuItemRepository, categoryRepository, articleRepository,
                new MenuLinkResolver(categoryRepository, articleRepository), eventPublisher);
        about = group(1, null, "Giới thiệu", 1);
        board = page(2, about, "Cơ cấu", "/ban-chu-nhiem", 1);
        list = page(3, board, "Danh sách", "/ban-chu-nhiem", 1);
        contact = page(4, null, "Liên hệ", "/lien-he", 2);
        when(menuItemRepository.findAllWithParent()).thenReturn(List.of(about, board, list, contact));
    }

    private MenuItemSaveRequest.MenuItemSaveRequestBuilder request() {
        return MenuItemSaveRequest.builder().title("Mục mới").linkType("GROUP_ONLY");
    }

    private String saveError(MenuItemSaveRequest request) {
        return assertThrows(AppException.class, () -> service.save(request)).getErrorCode();
    }

    @Test
    void save_rejectsItselfOrDescendantAsParent() {
        assertEquals(AdminConstants.E_MENU_PARENT_INVALID, saveError(request().id(1).parentId(1).build()));
        assertEquals(AdminConstants.E_MENU_PARENT_INVALID, saveError(request().id(1).parentId(3).build()));
        assertEquals(AdminConstants.E_MENU_PARENT_INVALID, saveError(request().parentId(99).build()));
        verify(menuItemRepository, never()).save(any());
    }

    @Test
    void save_rejectsFourthLevel() {
        assertEquals(AdminConstants.E_MENU_DEPTH_EXCEEDED, saveError(request().parentId(3).build()));
        // Nhánh 3 cấp không đặt được dưới mục cấp 1 khác
        assertEquals(AdminConstants.E_MENU_DEPTH_EXCEEDED, saveError(request().id(1).parentId(4).build()));
        verify(menuItemRepository, never()).save(any());
    }

    @Test
    void save_rejectsUnsafeCustomUrl() {
        for (String url : List.of("javascript:alert(1)", "JaVaScRiPt:alert(1)", "java\tscript:alert(1)",
                "data:text/html,x", "//evil.example", "/\\evil.example", "ftp://x", "abc")) {
            assertEquals(AdminConstants.E_MENU_URL_INVALID,
                    saveError(request().linkType("CUSTOM_URL").customUrl(url).build()), url);
        }
        assertEquals(AdminConstants.E_MENU_TARGET_REQUIRED,
                saveError(request().linkType("CUSTOM_URL").customUrl("  ").build()));
    }

    @Test
    void save_requiresTargetPerLinkType() {
        assertEquals(AdminConstants.E_MENU_TARGET_REQUIRED,
                saveError(request().linkType("INTERNAL_PAGE").internalPage("/admin").build()));
        assertEquals(AdminConstants.E_MENU_TARGET_REQUIRED, saveError(request().linkType("CATEGORY").build()));
        when(categoryRepository.findById(9)).thenReturn(Optional.empty());
        assertEquals(AdminConstants.E_MENU_TARGET_NOT_FOUND,
                saveError(request().linkType("CATEGORY").categoryId(9).build()));
        assertEquals(CommonConstants.E_VALIDATION_FAILED, saveError(request().linkType("SCRIPT").build()));
    }

    @Test
    void save_newCategoryItemStoresRefIdAndAppendsAmongSiblings() {
        when(categoryRepository.findById(7)).thenReturn(Optional.of(
                Category.builder().id(7).name("Kỹ năng").slug("ky-nang").build()));

        service.save(request().linkType("CATEGORY").categoryId(7).parentId(1).openInNewTab(true).build());

        ArgumentCaptor<MenuItem> saved = ArgumentCaptor.forClass(MenuItem.class);
        verify(menuItemRepository).save(saved.capture());
        assertEquals(MenuLinkType.CATEGORY, saved.getValue().getLinkType());
        assertEquals("/danh-muc/ky-nang", saved.getValue().getTargetUrl());
        assertEquals(7, saved.getValue().getRefId());
        assertEquals(2, saved.getValue().getDisplayOrder());
        assertEquals(about, saved.getValue().getParent());
        verify(eventPublisher).publishEvent(any(MenuChangedEvent.class));
    }

    @Test
    void parentOptions_excludeOwnBranchAndTooDeepTargets() {
        assertEquals(List.of(1, 4), service.getParentOptions(2).stream().map(MenuOptionResponse::getId).toList());
        assertEquals(List.of(1, 2, 4), service.getParentOptions(null).stream().map(MenuOptionResponse::getId).toList());
        assertEquals(List.of(), service.getParentOptions(1).stream().map(MenuOptionResponse::getId).toList());
    }

    @Test
    void delete_withChildrenRequiresMode() {
        AppException error = assertThrows(AppException.class, () -> service.delete(1, null));
        assertEquals(AdminConstants.E_MENU_DELETE_MODE_REQUIRED, error.getErrorCode());
        verify(menuItemRepository, never()).delete(any(MenuItem.class));
    }

    @Test
    void delete_branchRemovesLeavesFirst() {
        service.delete(1, MenuAdminService.DELETE_BRANCH);

        InOrder order = inOrder(menuItemRepository);
        order.verify(menuItemRepository).delete(list);
        order.verify(menuItemRepository).delete(board);
        order.verify(menuItemRepository).delete(about);
    }

    @Test
    void delete_promoteMovesChildrenIntoRemovedPosition() {
        service.delete(1, MenuAdminService.DELETE_PROMOTE);

        assertNull(board.getParent());
        assertEquals(1, board.getDisplayOrder());
        assertEquals(2, contact.getDisplayOrder());
        assertEquals(board, list.getParent());
        verify(menuItemRepository).delete(about);
        verify(menuItemRepository, never()).delete(board);
    }

    @Test
    void move_swapsWithSiblingAndRenumbers() {
        service.move(4, MenuAdminService.MOVE_UP);

        assertEquals(1, contact.getDisplayOrder());
        assertEquals(2, about.getDisplayOrder());
        verify(eventPublisher).publishEvent(any(MenuChangedEvent.class));
    }

    @Test
    void move_atEdgeOrWithUnknownDirectionDoesNothing() {
        service.move(1, MenuAdminService.MOVE_UP);
        service.move(1, "sideways");

        verify(menuItemRepository, never()).saveAll(any());
        verify(eventPublisher, never()).publishEvent(any(MenuChangedEvent.class));
    }
}
