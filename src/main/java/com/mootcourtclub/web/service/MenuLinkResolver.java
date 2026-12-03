package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.Article;
import com.mootcourtclub.web.entity.ArticleStatus;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.entity.MenuItem;
import com.mootcourtclub.web.entity.MenuLinkType;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Dựng đường dẫn thực của từng mục menu. Danh mục và bài viết lấy theo slug hiện tại qua ref_id;
 * mục không phân giải được (bị xóa, bài chưa xuất bản, link không an toàn) không có trong kết quả.
 * Phải gọi trong giao dịch đang mở.
 */
@Component
@RequiredArgsConstructor
public class MenuLinkResolver {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public Map<Integer, String> resolve(List<MenuItem> items) {
        Map<Integer, String> categorySlugs = loadCategorySlugs(refIds(items, MenuLinkType.CATEGORY));
        Map<Integer, String> articleSlugs = loadArticleSlugs(refIds(items, MenuLinkType.ARTICLE));
        Map<Integer, String> urls = new HashMap<>();
        for (MenuItem item : items) {
            String url = resolveOne(item, categorySlugs, articleSlugs);
            if (url != null) {
                urls.put(item.getId(), url);
            }
        }
        return urls;
    }

    private String resolveOne(MenuItem item, Map<Integer, String> categorySlugs, Map<Integer, String> articleSlugs) {
        return switch (item.getLinkType()) {
            case INTERNAL_PAGE -> CommonConstants.MENU_INTERNAL_PAGES.contains(item.getTargetUrl())
                    ? item.getTargetUrl() : null;
            case CUSTOM_URL -> Validator.isSafeMenuUrl(item.getTargetUrl()) ? item.getTargetUrl().trim() : null;
            case CATEGORY -> buildPath("/danh-muc/", categorySlugs.get(item.getRefId()));
            case ARTICLE -> buildPath("/tin-tuc/", articleSlugs.get(item.getRefId()));
            case GROUP_ONLY -> null;
        };
    }

    private String buildPath(String prefix, String slug) {
        return slug == null ? null : prefix + slug;
    }

    private List<Integer> refIds(List<MenuItem> items, MenuLinkType type) {
        return items.stream()
                .filter(item -> item.getLinkType() == type)
                .map(MenuItem::getRefId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
    }

    private Map<Integer, String> loadCategorySlugs(List<Integer> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return categoryRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Category::getId, Category::getSlug));
    }

    private Map<Integer, String> loadArticleSlugs(List<Integer> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        return articleRepository.findByIdInAndStatus(ids, ArticleStatus.PUBLISHED).stream()
                .collect(Collectors.toMap(Article::getId, Article::getSlug));
    }
}
