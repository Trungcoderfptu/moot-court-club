package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.BreadcrumbItem;
import com.mootcourtclub.web.dto.portal.MenuNodeResponse;
import com.mootcourtclub.web.dto.portal.MenuViewResponse;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.MenuItemRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.service.MenuLinkResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static com.mootcourtclub.web.service.MenuTestData.group;
import static com.mootcourtclub.web.service.MenuTestData.item;
import static com.mootcourtclub.web.service.MenuTestData.page;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MenuPublicServiceTest {

    @Mock
    private MenuItemRepository menuItemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArticleRepository articleRepository;

    private MenuPublicService service;

    @BeforeEach
    void setUp() {
        service = new MenuPublicService(menuItemRepository,
                new MenuLinkResolver(categoryRepository, articleRepository));
    }

    private List<MenuItem> sample() {
        MenuItem about = group(1, null, "Giới thiệu", 1);
        MenuItem board = page(2, about, "Cơ cấu", "/ban-chu-nhiem", 1);
        MenuItem list = page(3, board, "Danh sách", "/ban-chu-nhiem", 1);
        MenuItem news = page(4, null, "Tin tức", "/tin-tuc", 2);
        MenuItem category = item(5, news, "Kỹ năng", MenuLinkType.CATEGORY, "/danh-muc/cu", 1);
        category.setRefId(7);
        MenuItem article = item(6, news, "Bài đã gỡ", MenuLinkType.ARTICLE, "/tin-tuc/da-go", 2);
        article.setRefId(8);
        MenuItem hidden = page(7, null, "Ẩn", "/lien-he", 3);
        hidden.setIsActive(false);
        MenuItem underHidden = page(8, hidden, "Con của mục ẩn", "/thanh-tuu", 1);
        MenuItem emptyGroup = group(9, null, "Nhóm rỗng", 4);
        MenuItem unsafe = item(10, null, "Xấu", MenuLinkType.CUSTOM_URL, "javascript:alert(1)", 5);
        return List.of(about, board, list, news, category, article, hidden, underHidden, emptyGroup, unsafe);
    }

    private void givenSample() {
        when(menuItemRepository.findAllWithParent()).thenReturn(sample());
        when(categoryRepository.findAllById(List.of(7))).thenReturn(List.of(
                Category.builder().id(7).name("Kỹ năng").slug("slug-moi").build()));
        when(articleRepository.findByIdInAndStatus(List.of(8), ArticleStatus.PUBLISHED)).thenReturn(List.of());
    }

    @Test
    void tree_filtersInactiveBrokenAndEmptyItemsAndFollowsCurrentSlug() {
        givenSample();

        List<MenuNodeResponse> tree = service.getMenuTree();

        assertEquals(List.of("Giới thiệu", "Tin tức"), tree.stream().map(MenuNodeResponse::getTitle).toList());
        assertNull(tree.get(0).getUrl());
        assertEquals(3, tree.get(0).getChildren().get(0).getChildren().get(0).getLevel());
        assertEquals(List.of("/danh-muc/slug-moi"),
                tree.get(1).getChildren().stream().map(MenuNodeResponse::getUrl).toList());
    }

    @Test
    void tree_isCachedUntilMenuChanges() {
        givenSample();

        service.getMenuTree();
        service.getMenuTree();
        verify(menuItemRepository, times(1)).findAllWithParent();

        service.onMenuChanged(new MenuChangedEvent());
        service.getMenuTree();
        verify(menuItemRepository, times(2)).findAllWithParent();
    }

    @Test
    void view_marksShallowestMatchAndBuildsBreadcrumbs() {
        givenSample();
        List<MenuNodeResponse> tree = service.getMenuTree();

        MenuViewResponse view = service.buildView(tree, "/ban-chu-nhiem");

        assertEquals("page", view.ariaCurrent(2));
        assertEquals("true", view.ariaCurrent(1));
        assertNull(view.ariaCurrent(3));
        assertEquals(List.of("Giới thiệu", "Cơ cấu"),
                view.getBreadcrumbs().stream().map(BreadcrumbItem::getTitle).toList());
    }

    @Test
    void view_marksNewsBranchForSubPagesAndNothingForHome() {
        givenSample();
        List<MenuNodeResponse> tree = service.getMenuTree();

        MenuViewResponse detail = service.buildView(tree, "/tin-tuc/mot-bai");
        assertEquals("true", detail.ariaCurrent(4));
        assertNull(detail.getCurrentId());

        MenuViewResponse home = service.buildView(tree, "/");
        assertEquals(true, home.isHome());
        assertEquals(List.of(), home.getBreadcrumbs());
    }
}
