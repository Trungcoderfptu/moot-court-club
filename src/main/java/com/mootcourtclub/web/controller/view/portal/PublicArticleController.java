package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.ArticleCardResponse;
import com.mootcourtclub.web.dto.portal.ArticleDetailResponse;
import com.mootcourtclub.web.dto.portal.CategoryResponse;
import com.mootcourtclub.web.dto.portal.CommentCreateRequest;
import com.mootcourtclub.web.dto.portal.PageResponse;
import com.mootcourtclub.web.dto.portal.PublicCommentResponse;
import com.mootcourtclub.web.dto.portal.TagResponse;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.CommentPublicService;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.PortalConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Controller for public news portal pages (All Articles, Category Articles, Tag Articles, Article Detail).
 */
@Controller
@RequiredArgsConstructor
public class PublicArticleController {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("vi-VN");
    private static final String VIEW_ARTICLE_LIST = "public/article_list";
    private static final String VIEW_ARTICLE_DETAIL = "public/article_detail";
    private static final String REDIRECT_LAST_COMMENT_PAGE = "redirect:/tin-tuc/{slug}?commentPage={commentPage}#comments";

    private final ArticlePublicService articlePublicService;
    private final CommentPublicService commentPublicService;
    private final MessageSource messageSource;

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
        model.addAttribute("pageTitle", resolveMessage(PortalConstants.MSG_ARTICLE_LIST_TITLE));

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
        model.addAttribute("pageTitle", resolveMessage(PortalConstants.MSG_ARTICLE_TAG_TITLE, tag.getName()));

        return VIEW_ARTICLE_LIST;
    }

    /**
     * Displays detailed view of a published article by slug.
     * Tracks unique view count per session using ConcurrentHashMap-backed key set.
     * A comment page beyond the last one redirects to the last page.
     *
     * @param slug               article slug
     * @param commentPage        1-based comment page
     * @param request            HTTP request
     * @param session            HTTP session
     * @param model              UI model
     * @param redirectAttributes attributes for the redirect to the last comment page
     * @return article detail view name or redirect
     */
    @GetMapping("/tin-tuc/{slug}")
    public String articleDetail(
            @PathVariable("slug") String slug,
            @RequestParam(name = "commentPage", defaultValue = "1") int commentPage,
            HttpServletRequest request,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        ArticleDetailResponse article = articlePublicService.getArticleDetail(slug);

        int commentPageIndex = toCommentPageIndex(commentPage);
        PageResponse<PublicCommentResponse> commentsPage = commentPublicService.getApprovedComments(
                article.getId(),
                PageRequest.of(commentPageIndex, PortalConstants.PUBLIC_COMMENT_PAGE_SIZE)
        );
        if (isBeyondLastPage(commentsPage, commentPageIndex)) {
            redirectAttributes.addAttribute("slug", slug);
            redirectAttributes.addAttribute("commentPage", commentsPage.getTotalPages());
            return REDIRECT_LAST_COMMENT_PAGE;
        }

        @SuppressWarnings("unchecked")
        Set<Integer> viewedIds = (Set<Integer>) session.getAttribute(CommonConstants.SESSION_VIEWED_ARTICLES);
        if (viewedIds == null) {
            viewedIds = ConcurrentHashMap.newKeySet();
            session.setAttribute(CommonConstants.SESSION_VIEWED_ARTICLES, viewedIds);
        }

        if (viewedIds.add(article.getId())) {
            articlePublicService.incrementViewCount(article.getId());
            article.setViewCount(article.getViewCount() + 1);
        }

        String currentUrl = request.getRequestURL().toString();
        String origin = buildOrigin(request);
        String ogImage = resolveAbsoluteUrl(article.getThumbnailUrl(), origin);

        if (!model.containsAttribute("commentForm")) {
            model.addAttribute("commentForm", new CommentCreateRequest());
        }

        model.addAttribute("article", article);
        model.addAttribute("currentUrl", currentUrl);
        model.addAttribute("ogImage", ogImage);
        model.addAttribute("commentsPage", commentsPage);
        model.addAttribute("hideHeaderFlash", Boolean.TRUE);

        return VIEW_ARTICLE_DETAIL;
    }

    // Chặn trên để offset truy vấn (chỉ số trang x cỡ trang) không vượt quá kiểu int
    private int toCommentPageIndex(int commentPage) {
        int maxIndex = Integer.MAX_VALUE / PortalConstants.PUBLIC_COMMENT_PAGE_SIZE;
        return commentPage <= 1 ? 0 : Math.min(commentPage - 1, maxIndex);
    }

    private boolean isBeyondLastPage(PageResponse<?> page, int pageIndex) {
        return page.getTotalPages() > 0 && pageIndex >= page.getTotalPages();
    }

    private String buildOrigin(HttpServletRequest request) {
        String scheme = request.getScheme();
        String serverName = request.getServerName();
        int serverPort = request.getServerPort();
        boolean isDefaultPort = ("http".equalsIgnoreCase(scheme) && serverPort == 80)
                || ("https".equalsIgnoreCase(scheme) && serverPort == 443);
        return isDefaultPort ? scheme + "://" + serverName : scheme + "://" + serverName + ":" + serverPort;
    }

    private String resolveAbsoluteUrl(String pathOrUrl, String origin) {
        if (pathOrUrl == null || pathOrUrl.isBlank()) {
            return null;
        }
        String trimmed = pathOrUrl.trim();
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        if (trimmed.startsWith("/")) {
            return origin + trimmed;
        }
        return origin + "/" + trimmed;
    }

    private String resolveMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, DEFAULT_LOCALE);
    }
}
