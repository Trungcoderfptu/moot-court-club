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
import com.mootcourtclub.web.util.PageIndexUtil;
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

import java.util.OptionalInt;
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
    private static final String REDIRECT_CATEGORY_LIST = "redirect:/danh-muc/{slug}";
    private static final String REDIRECT_TAG_LIST = "redirect:/the/{slug}";
    private static final String VIEW_ARTICLE_DETAIL = "public/article_detail";
    private static final String REDIRECT_COMMENT_PAGE = "redirect:/tin-tuc/{slug}?commentPage={commentPage}#comments";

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
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        long requestedIndex = (long) page - 1;
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                null,
                null,
                keyword,
                PageIndexUtil.toQueryIndex(requestedIndex, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE),
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );
        OptionalInt validIndex = PageIndexUtil.redirectIndex(requestedIndex, pageData.getTotalPages());
        if (validIndex.isPresent()) {
            return redirectToListPage("redirect:/tin-tuc", validIndex.getAsInt(), keyword, redirectAttributes);
        }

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
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        CategoryResponse category = articlePublicService.getCategoryBySlug(slug);
        long requestedIndex = (long) page - 1;
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                slug,
                null,
                keyword,
                PageIndexUtil.toQueryIndex(requestedIndex, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE),
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );
        OptionalInt validIndex = PageIndexUtil.redirectIndex(requestedIndex, pageData.getTotalPages());
        if (validIndex.isPresent()) {
            redirectAttributes.addAttribute("slug", slug);
            return redirectToListPage(REDIRECT_CATEGORY_LIST, validIndex.getAsInt(), keyword, redirectAttributes);
        }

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
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        TagResponse tag = articlePublicService.getTagBySlug(slug);
        long requestedIndex = (long) page - 1;
        PageResponse<ArticleCardResponse> pageData = articlePublicService.getArticlePage(
                null,
                slug,
                keyword,
                PageIndexUtil.toQueryIndex(requestedIndex, PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE),
                PortalConstants.PUBLIC_ARTICLE_PAGE_SIZE
        );
        OptionalInt validIndex = PageIndexUtil.redirectIndex(requestedIndex, pageData.getTotalPages());
        if (validIndex.isPresent()) {
            redirectAttributes.addAttribute("slug", slug);
            return redirectToListPage(REDIRECT_TAG_LIST, validIndex.getAsInt(), keyword, redirectAttributes);
        }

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
     * A comment page outside the valid range redirects to the nearest valid page.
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

        long requestedIndex = (long) commentPage - 1;
        PageResponse<PublicCommentResponse> commentsPage = commentPublicService.getApprovedComments(
                article.getId(),
                PageRequest.of(PageIndexUtil.toQueryIndex(requestedIndex, PortalConstants.PUBLIC_COMMENT_PAGE_SIZE),
                        PortalConstants.PUBLIC_COMMENT_PAGE_SIZE)
        );
        OptionalInt validIndex = PageIndexUtil.redirectIndex(requestedIndex, commentsPage.getTotalPages());
        if (validIndex.isPresent()) {
            redirectAttributes.addAttribute("slug", slug);
            redirectAttributes.addAttribute("commentPage", validIndex.getAsInt() + 1);
            return REDIRECT_COMMENT_PAGE;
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

    // URL công khai đánh số trang từ 1; giữ lại từ khóa đang tìm
    private String redirectToListPage(String target, int pageIndex, String keyword, RedirectAttributes redirectAttributes) {
        if (keyword != null && !keyword.isBlank()) {
            redirectAttributes.addAttribute("keyword", keyword);
        }
        redirectAttributes.addAttribute("page", pageIndex + 1);
        return target;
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
