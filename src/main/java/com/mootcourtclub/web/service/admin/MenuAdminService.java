package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.MenuItemAdminResponse;
import com.mootcourtclub.web.dto.admin.MenuItemSaveRequest;
import com.mootcourtclub.web.dto.admin.MenuOptionResponse;
import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.repository.MenuItemRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.service.MenuLinkResolver;
import com.mootcourtclub.web.service.MenuTreeSupport;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Quản lý cây menu điều hướng (FR-04.08). Quy tắc BR-03: không tạo vòng lặp, tối đa 3 cấp,
 * xóa mục có con phải chọn xóa cả nhánh hoặc đẩy con lên cấp trên.
 */
@Service
@RequiredArgsConstructor
public class MenuAdminService {

    public static final String DELETE_BRANCH = "BRANCH";
    public static final String DELETE_PROMOTE = "PROMOTE";
    public static final String MOVE_UP = "up";
    public static final String MOVE_DOWN = "down";

    private static final int MAX_TITLE_LENGTH = 100;
    private static final int MAX_URL_LENGTH = 500;
    private static final String CATEGORY_PATH = "/danh-muc/";
    private static final String ARTICLE_PATH = "/tin-tuc/";

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final MenuLinkResolver menuLinkResolver;
    private final ApplicationEventPublisher eventPublisher;

    private record LinkTarget(String url, Integer refId) {
    }

    @Transactional(readOnly = true)
    public List<MenuItemAdminResponse> getMenuList() {
        List<MenuItem> all = menuItemRepository.findAllWithParent();
        MenuTreeSupport tree = MenuTreeSupport.of(all);
        Map<Integer, String> urls = menuLinkResolver.resolve(all);
        return tree.preOrder().stream().map(item -> toRow(tree, item, urls)).toList();
    }

    @Transactional(readOnly = true)
    public MenuItemSaveRequest getFormById(Integer id) {
        MenuTreeSupport tree = loadTree();
        MenuItem item = findOrThrow(tree, id);
        MenuLinkType type = item.getLinkType();
        return MenuItemSaveRequest.builder()
                .id(item.getId())
                .parentId(MenuTreeSupport.parentIdOf(item))
                .title(item.getTitle())
                .linkType(type.name())
                .internalPage(type == MenuLinkType.INTERNAL_PAGE ? item.getTargetUrl() : null)
                .categoryId(type == MenuLinkType.CATEGORY ? item.getRefId() : null)
                .articleId(type == MenuLinkType.ARTICLE ? item.getRefId() : null)
                .customUrl(type == MenuLinkType.CUSTOM_URL ? item.getTargetUrl() : null)
                .openInNewTab(item.getOpenInNewTab())
                .displayOrder(item.getDisplayOrder())
                .isActive(item.getIsActive())
                .build();
    }

    /** Mục cha hợp lệ: không phải chính nó hay con cháu, và đặt nhánh vào đó không quá 3 cấp. */
    @Transactional(readOnly = true)
    public List<MenuOptionResponse> getParentOptions(Integer editingId) {
        MenuTreeSupport tree = loadTree();
        Set<Integer> excluded = branchIds(tree, editingId);
        int height = editingId == null || tree.find(editingId) == null ? 1 : tree.heightOf(editingId);
        return tree.preOrder().stream()
                .filter(item -> !excluded.contains(item.getId()))
                .filter(item -> tree.levelOf(item.getId()) + height <= CommonConstants.MENU_MAX_DEPTH)
                .map(item -> new MenuOptionResponse(item.getId(), item.getTitle(), tree.levelOf(item.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MenuOptionResponse> getCategoryOptions() {
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc().stream()
                .map(category -> new MenuOptionResponse(category.getId(), category.getName(), 1))
                .toList();
    }

    /** Bài đã xuất bản mới nhất; bài đang được mục sửa trỏ tới luôn có trong danh sách. */
    @Transactional(readOnly = true)
    public List<MenuOptionResponse> getArticleOptions(Integer selectedId) {
        List<Article> articles = new ArrayList<>(articleRepository.findByStatusOrderByPublishedAtDesc(
                ArticleStatus.PUBLISHED, PageRequest.of(0, AdminConstants.MENU_ARTICLE_OPTION_LIMIT)).getContent());
        if (selectedId != null && articles.stream().noneMatch(article -> selectedId.equals(article.getId()))) {
            articles.addAll(articleRepository.findByIdInAndStatus(List.of(selectedId), ArticleStatus.PUBLISHED));
        }
        return articles.stream()
                .map(article -> new MenuOptionResponse(article.getId(), article.getTitle(), 1))
                .toList();
    }

    @Transactional
    public void save(MenuItemSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        Validator.validateLength(request.getTitle(), 1, MAX_TITLE_LENGTH, CommonConstants.E_INVALID_LENGTH);
        MenuTreeSupport tree = loadTree();
        MenuItem item = request.getId() == null ? new MenuItem() : findOrThrow(tree, request.getId());
        MenuItem parent = resolveParent(tree, request.getId(), request.getParentId());
        MenuLinkType type = parseLinkType(request.getLinkType());
        LinkTarget target = resolveTarget(type, request);

        boolean moved = request.getId() == null
                || !Objects.equals(MenuTreeSupport.parentIdOf(item), request.getParentId());
        item.setDisplayOrder(resolveDisplayOrder(tree, request, item, moved));
        item.setParent(parent);
        item.setTitle(request.getTitle().trim());
        item.setLinkType(type);
        item.setTargetUrl(target.url());
        item.setRefId(target.refId());
        item.setOpenInNewTab(type != MenuLinkType.GROUP_ONLY && Boolean.TRUE.equals(request.getOpenInNewTab()));
        item.setIsActive(Boolean.TRUE.equals(request.getIsActive()));
        menuItemRepository.save(item);
        publishChange();
    }

    @Transactional
    public void toggleActive(Integer id) {
        MenuItem item = findOrThrow(loadTree(), id);
        item.setIsActive(!Boolean.TRUE.equals(item.getIsActive()));
        menuItemRepository.save(item);
        publishChange();
    }

    /** Đổi chỗ với mục liền kề cùng cấp rồi đánh lại thứ tự 1..n cho cả nhóm. */
    @Transactional
    public void move(Integer id, String direction) {
        MenuTreeSupport tree = loadTree();
        MenuItem item = findOrThrow(tree, id);
        List<MenuItem> siblings = new ArrayList<>(tree.siblingsOf(item));
        int index = siblings.indexOf(item);
        int target = MOVE_UP.equals(direction) ? index - 1 : index + 1;
        if ((!MOVE_UP.equals(direction) && !MOVE_DOWN.equals(direction)) || target < 0 || target >= siblings.size()) {
            return;
        }
        siblings.set(index, siblings.get(target));
        siblings.set(target, item);
        renumber(siblings);
        menuItemRepository.saveAll(siblings);
        publishChange();
    }

    @Transactional
    public void delete(Integer id, String mode) {
        MenuTreeSupport tree = loadTree();
        MenuItem item = findOrThrow(tree, id);
        List<MenuItem> children = tree.childrenOf(id);
        if (!children.isEmpty()) {
            if (DELETE_BRANCH.equals(mode)) {
                deleteDescendants(tree.descendantsOf(id));
            } else if (DELETE_PROMOTE.equals(mode)) {
                promoteChildren(tree, item, children);
            } else {
                throw new AppException(AdminConstants.E_MENU_DELETE_MODE_REQUIRED, HttpStatus.CONFLICT);
            }
        }
        menuItemRepository.delete(item);
        publishChange();
    }

    /** Xóa từ lá lên để không vi phạm khóa ngoại parent_id. */
    private void deleteDescendants(List<MenuItem> descendantsInPreOrder) {
        for (int index = descendantsInPreOrder.size() - 1; index >= 0; index--) {
            menuItemRepository.delete(descendantsInPreOrder.get(index));
            menuItemRepository.flush();
        }
    }

    /** Các con lên cấp cha, đứng đúng vị trí của mục bị xóa. */
    private void promoteChildren(MenuTreeSupport tree, MenuItem removed, List<MenuItem> children) {
        List<MenuItem> siblings = new ArrayList<>(tree.siblingsOf(removed));
        int position = siblings.indexOf(removed);
        siblings.remove(position);
        siblings.addAll(position, children);
        children.forEach(child -> child.setParent(removed.getParent()));
        renumber(siblings);
        menuItemRepository.saveAll(siblings);
        menuItemRepository.flush();
    }

    private void renumber(List<MenuItem> siblings) {
        for (int index = 0; index < siblings.size(); index++) {
            siblings.get(index).setDisplayOrder(index + 1);
        }
    }

    /**
     * Dùng số admin nhập; khi chuyển sang nhóm khác mà không đổi số (hoặc bỏ trống) thì xếp cuối nhóm mới.
     */
    private int resolveDisplayOrder(MenuTreeSupport tree, MenuItemSaveRequest request, MenuItem item, boolean moved) {
        boolean keptOldNumberWhileMoving = moved && request.getId() != null
                && Objects.equals(request.getDisplayOrder(), item.getDisplayOrder());
        if (request.getDisplayOrder() != null && !keptOldNumberWhileMoving) {
            return Math.max(0, request.getDisplayOrder());
        }
        if (!moved) {
            return item.getDisplayOrder();
        }
        List<MenuItem> siblings = request.getParentId() == null ? tree.roots() : tree.childrenOf(request.getParentId());
        return siblings.stream()
                .filter(sibling -> !sibling.equals(item))
                .mapToInt(MenuItem::getDisplayOrder)
                .max()
                .orElse(0) + 1;
    }

    private MenuItem resolveParent(MenuTreeSupport tree, Integer itemId, Integer parentId) {
        if (parentId == null) {
            return null;
        }
        MenuItem parent = tree.find(parentId);
        if (parent == null || branchIds(tree, itemId).contains(parentId)) {
            throw new AppException(AdminConstants.E_MENU_PARENT_INVALID, HttpStatus.BAD_REQUEST);
        }
        int height = itemId == null ? 1 : tree.heightOf(itemId);
        if (tree.levelOf(parentId) + height > CommonConstants.MENU_MAX_DEPTH) {
            throw new AppException(AdminConstants.E_MENU_DEPTH_EXCEEDED, HttpStatus.BAD_REQUEST);
        }
        return parent;
    }

    private Set<Integer> branchIds(MenuTreeSupport tree, Integer id) {
        if (id == null) {
            return Set.of();
        }
        Set<Integer> ids = tree.descendantsOf(id).stream().map(MenuItem::getId).collect(Collectors.toSet());
        ids.add(id);
        return ids;
    }

    private LinkTarget resolveTarget(MenuLinkType type, MenuItemSaveRequest request) {
        return switch (type) {
            case INTERNAL_PAGE -> internalTarget(request.getInternalPage());
            case CATEGORY -> categoryTarget(request.getCategoryId());
            case ARTICLE -> articleTarget(request.getArticleId());
            case CUSTOM_URL -> customTarget(request.getCustomUrl());
            case GROUP_ONLY -> new LinkTarget(null, null);
        };
    }

    private LinkTarget internalTarget(String page) {
        if (page == null || !CommonConstants.MENU_INTERNAL_PAGES.contains(page)) {
            throw new AppException(AdminConstants.E_MENU_TARGET_REQUIRED, HttpStatus.BAD_REQUEST);
        }
        return new LinkTarget(page, null);
    }

    private LinkTarget categoryTarget(Integer categoryId) {
        requireTarget(categoryId);
        return categoryRepository.findById(categoryId)
                .map(category -> new LinkTarget(CATEGORY_PATH + category.getSlug(), category.getId()))
                .orElseThrow(() -> new AppException(AdminConstants.E_MENU_TARGET_NOT_FOUND, HttpStatus.BAD_REQUEST));
    }

    private void requireTarget(Integer refId) {
        if (refId == null) {
            throw new AppException(AdminConstants.E_MENU_TARGET_REQUIRED, HttpStatus.BAD_REQUEST);
        }
    }

    private LinkTarget articleTarget(Integer articleId) {
        requireTarget(articleId);
        return articleRepository.findByIdInAndStatus(List.of(articleId), ArticleStatus.PUBLISHED).stream()
                .findFirst()
                .map(article -> new LinkTarget(ARTICLE_PATH + article.getSlug(), article.getId()))
                .orElseThrow(() -> new AppException(AdminConstants.E_MENU_TARGET_NOT_FOUND, HttpStatus.BAD_REQUEST));
    }

    private LinkTarget customTarget(String url) {
        Validator.requireNonBlank(url, AdminConstants.E_MENU_TARGET_REQUIRED);
        if (url.trim().length() > MAX_URL_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 1, MAX_URL_LENGTH);
        }
        Validator.validateMenuUrl(url, AdminConstants.E_MENU_URL_INVALID);
        return new LinkTarget(url.trim(), null);
    }

    private MenuLinkType parseLinkType(String value) {
        for (MenuLinkType type : MenuLinkType.values()) {
            if (type.name().equals(value)) {
                return type;
            }
        }
        throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
    }

    private MenuTreeSupport loadTree() {
        return MenuTreeSupport.of(menuItemRepository.findAllWithParent());
    }

    private MenuItem findOrThrow(MenuTreeSupport tree, Integer id) {
        MenuItem item = id == null ? null : tree.find(id);
        if (item == null) {
            throw new AppException(AdminConstants.E_MENU_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return item;
    }

    private void publishChange() {
        eventPublisher.publishEvent(new MenuChangedEvent());
    }

    private MenuItemAdminResponse toRow(MenuTreeSupport tree, MenuItem item, Map<Integer, String> urls) {
        List<MenuItem> siblings = tree.siblingsOf(item);
        int index = siblings.indexOf(item);
        String url = urls.get(item.getId());
        return MenuItemAdminResponse.builder()
                .id(item.getId())
                .title(item.getTitle())
                .linkType(item.getLinkType().name())
                .url(url != null ? url : item.getTargetUrl())
                .level(tree.levelOf(item.getId()))
                .displayOrder(item.getDisplayOrder())
                .active(Boolean.TRUE.equals(item.getIsActive()))
                .openInNewTab(Boolean.TRUE.equals(item.getOpenInNewTab()))
                .childCount(tree.descendantsOf(item.getId()).size())
                .canMoveUp(index > 0)
                .canMoveDown(index < siblings.size() - 1)
                .broken(url == null && item.getLinkType() != MenuLinkType.GROUP_ONLY)
                .build();
    }
}
