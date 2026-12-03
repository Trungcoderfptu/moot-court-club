package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.BreadcrumbItem;
import com.mootcourtclub.web.dto.portal.MenuNodeResponse;
import com.mootcourtclub.web.dto.portal.MenuViewResponse;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.repository.MenuItemRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.service.MenuLinkResolver;
import com.mootcourtclub.web.service.MenuTreeSupport;
import com.mootcourtclub.web.util.CommonConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Menu public (FR-01.06). Cây đã dựng được giữ trong bộ nhớ, bỏ đi khi admin sửa menu, danh mục
 * hoặc bài viết, và hết hạn sau 10 phút để nhận cả thay đổi sửa trực tiếp trong CSDL.
 */
@Service
@RequiredArgsConstructor
public class MenuPublicService {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);
    private static final String HOME_PATH = "/";
    private static final String NEWS_PATH = "/tin-tuc";
    private static final List<String> NEWS_SUB_PREFIXES = List.of("/tin-tuc/", "/danh-muc/", "/the/");

    private final MenuItemRepository menuItemRepository;
    private final MenuLinkResolver menuLinkResolver;

    private volatile CachedMenu cache;

    private record CachedMenu(List<MenuNodeResponse> items, long loadedAtNanos) {
    }

    @Transactional(readOnly = true)
    public List<MenuNodeResponse> getMenuTree() {
        CachedMenu current = cache;
        if (current != null && System.nanoTime() - current.loadedAtNanos() < CACHE_TTL.toNanos()) {
            return current.items();
        }
        List<MenuNodeResponse> items = buildTree();
        cache = new CachedMenu(items, System.nanoTime());
        return items;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onMenuChanged(MenuChangedEvent event) {
        cache = null;
    }

    /**
     * Đánh dấu mục đang mở theo đường dẫn: khớp đúng thì chọn mục nông nhất; không khớp mà là trang
     * con của Tin tức thì đánh dấu nhánh Tin tức.
     */
    public MenuViewResponse buildView(List<MenuNodeResponse> items, String path) {
        List<MenuNodeResponse> trail = findShallowestTrail(items, path);
        boolean exact = trail != null;
        if (!exact && isNewsSubPage(path)) {
            trail = findShallowestTrail(items, NEWS_PATH);
        }
        if (trail == null) {
            trail = List.of();
        }
        Integer currentId = exact ? trail.get(trail.size() - 1).getId() : null;
        Set<Integer> trailIds = new HashSet<>();
        trail.forEach(node -> trailIds.add(node.getId()));
        trailIds.remove(currentId);
        return MenuViewResponse.builder()
                .items(items)
                .currentId(currentId)
                .trailIds(trailIds)
                .home(HOME_PATH.equals(path))
                .breadcrumbs(trail.stream().map(node -> new BreadcrumbItem(node.getTitle(), node.getUrl())).toList())
                .build();
    }

    private boolean isNewsSubPage(String path) {
        return path != null && NEWS_SUB_PREFIXES.stream().anyMatch(path::startsWith);
    }

    private List<MenuNodeResponse> findShallowestTrail(List<MenuNodeResponse> items, String path) {
        if (path == null || HOME_PATH.equals(path)) {
            return null;
        }
        List<List<MenuNodeResponse>> level = items.stream().map(List::of).toList();
        while (!level.isEmpty()) {
            List<List<MenuNodeResponse>> next = new ArrayList<>();
            for (List<MenuNodeResponse> trail : level) {
                MenuNodeResponse node = trail.get(trail.size() - 1);
                if (path.equals(node.getUrl())) {
                    return trail;
                }
                node.getChildren().forEach(child -> next.add(append(trail, child)));
            }
            level = next;
        }
        return null;
    }

    private List<MenuNodeResponse> append(List<MenuNodeResponse> trail, MenuNodeResponse child) {
        List<MenuNodeResponse> longer = new ArrayList<>(trail);
        longer.add(child);
        return longer;
    }

    private List<MenuNodeResponse> buildTree() {
        List<MenuItem> all = menuItemRepository.findAllWithParent();
        MenuTreeSupport tree = MenuTreeSupport.of(all);
        Map<Integer, String> urls = menuLinkResolver.resolve(all);
        return toNodes(tree, tree.roots(), urls, 1);
    }

    /** Mục tắt thì cả nhánh ẩn; mục không có link và không còn con nào hiển thị cũng ẩn. */
    private List<MenuNodeResponse> toNodes(MenuTreeSupport tree, List<MenuItem> items,
                                           Map<Integer, String> urls, int level) {
        if (level > CommonConstants.MENU_MAX_DEPTH) {
            return List.of();
        }
        List<MenuNodeResponse> nodes = new ArrayList<>();
        for (MenuItem item : items) {
            if (!Boolean.TRUE.equals(item.getIsActive())) {
                continue;
            }
            List<MenuNodeResponse> children = toNodes(tree, tree.childrenOf(item.getId()), urls, level + 1);
            String url = item.getLinkType() == MenuLinkType.GROUP_ONLY ? null : urls.get(item.getId());
            if (url == null && children.isEmpty()) {
                continue;
            }
            nodes.add(MenuNodeResponse.builder()
                    .id(item.getId())
                    .title(item.getTitle())
                    .url(url)
                    .openInNewTab(Boolean.TRUE.equals(item.getOpenInNewTab()))
                    .level(level)
                    .children(List.copyOf(children))
                    .build());
        }
        return List.copyOf(nodes);
    }
}
