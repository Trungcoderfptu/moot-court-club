package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.util.PortalConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller for public news portal pages (All Articles, Category Articles, Tag Articles).
 */
@Controller
@RequiredArgsConstructor
public class PublicArticleController {

    private static final String VIEW_ARTICLE_LIST = "public/article_list";
    private static final String DEFAULT_PAGE_TITLE = "Tin tức & Hoạt động";

    private final ArticlePublicService articlePublicService;

    /**
     * Displays paginated articles list with optional search keyword.
     *
     * @param keyword search keyword
     * @param page    1-based page number (defaults to 1)
     * @param model   UI model
     * @return article list view name
     */
    @GetMapping("/tin-tuc")
    public String articleList(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model
    ) {
        int zeroBasedPage = Math.max(0, page - 1);
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                null,
                null,
                keyword,
                zeroBasedPage,
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );

        model.addAttribute("pageData", pageData);
        model.addAttribute("categories", articlePublicService.getActiveCategories());
        model.addAttribute("tags", articlePublicService.getAllTags());
        model.addAttribute("currentCategory", null);
        model.addAttribute("currentTag", null);
        model.addAttribute("keyword", keyword);
        model.addAttribute("baseUrl", "/tin-tuc");
        model.addAttribute("pageTitle", DEFAULT_PAGE_TITLE);

        return VIEW_ARTICLE_LIST;
    }

    /**
     * Displays paginated articles filtered by category slug.
     *
     * @param slug    category slug
     * @param keyword search keyword within category
     * @param page    1-based page number (defaults to 1)
     * @param model   UI model
     * @return article list view name
     */
    @GetMapping("/danh-muc/{slug}")
    public String articlesByCategory(
            @PathVariable("slug") String slug,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model
    ) {
        CategoryResponse category = articlePublicService.getCategoryBySlug(slug);
        int zeroBasedPage = Math.max(0, page - 1);
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                slug,
                null,
                keyword,
                zeroBasedPage,
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );

        model.addAttribute("pageData", pageData);
        model.addAttribute("categories", articlePublicService.getActiveCategories());
        model.addAttribute("tags", articlePublicService.getAllTags());
        model.addAttribute("currentCategory", category);
        model.addAttribute("currentTag", null);
        model.addAttribute("keyword", keyword);
        model.addAttribute("baseUrl", "/danh-muc/" + slug);
        model.addAttribute("pageTitle", category.getName());
        model.addAttribute("metaDescription", category.getDescription());

        return VIEW_ARTICLE_LIST;
    }

    /**
     * Displays paginated articles filtered by tag slug.
     *
     * @param slug    tag slug
     * @param keyword search keyword within tag
     * @param page    1-based page number (defaults to 1)
     * @param model   UI model
     * @return article list view name
     */
    @GetMapping("/the/{slug}")
    public String articlesByTag(
            @PathVariable("slug") String slug,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "1") int page,
            Model model
    ) {
        TagResponse tag = articlePublicService.getTagBySlug(slug);
        int zeroBasedPage = Math.max(0, page - 1);
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                null,
                slug,
                keyword,
                zeroBasedPage,
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );

        model.addAttribute("pageData", pageData);
        model.addAttribute("categories", articlePublicService.getActiveCategories());
        model.addAttribute("tags", articlePublicService.getAllTags());
        model.addAttribute("currentCategory", null);
        model.addAttribute("currentTag", tag);
        model.addAttribute("keyword", keyword);
        model.addAttribute("baseUrl", "/the/" + slug);
        model.addAttribute("pageTitle", "Thẻ: " + tag.getName());

        return VIEW_ARTICLE_LIST;
    }
}
