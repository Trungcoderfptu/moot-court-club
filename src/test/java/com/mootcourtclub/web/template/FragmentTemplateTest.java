package com.mootcourtclub.web.template;

import com.mootcourtclub.web.dto.portal.MenuNodeResponse;
import com.mootcourtclub.web.dto.portal.MenuViewResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockServletContext;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;
import org.thymeleaf.templateresolver.StringTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FragmentTemplateTest {

    private SpringTemplateEngine templateEngine;
    private JakartaServletWebApplication webApplication;

    @BeforeEach
    void setUp() {
        ClassLoaderTemplateResolver fileResolver = new ClassLoaderTemplateResolver();
        fileResolver.setPrefix("templates/");
        fileResolver.setSuffix(".html");
        fileResolver.setTemplateMode(TemplateMode.HTML);
        fileResolver.setCharacterEncoding(StandardCharsets.UTF_8.name());
        fileResolver.setOrder(1);
        fileResolver.setCheckExistence(true);

        StringTemplateResolver stringResolver = new StringTemplateResolver();
        stringResolver.setTemplateMode(TemplateMode.HTML);
        stringResolver.setOrder(2);

        templateEngine = new SpringTemplateEngine();
        templateEngine.addTemplateResolver(fileResolver);
        templateEngine.addTemplateResolver(stringResolver);

        webApplication = JakartaServletWebApplication.buildApplication(new MockServletContext());
    }

    private WebContext newWebContext() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        return new WebContext(webApplication.buildExchange(request, response), Locale.forLanguageTag("vi-VN"));
    }

    @Test
    void publicLayout_shouldRenderWithSeoValuesAndFlashMessages() {
        String childTemplate = """
                <!DOCTYPE html>
                <html lang="vi" xmlns:th="http://www.thymeleaf.org"
                      th:replace="~{fragments/public_layout :: layout(${title}, ${metaDesc}, ${ogImg}, ~{::section})}">
                <body>
                <section>
                    <h1>Nội dung thử nghiệm</h1>
                </section>
                </body>
                </html>
                """;

        WebContext ctx = newWebContext();
        ctx.setVariable("title", "Trang chủ");
        ctx.setVariable("metaDesc", "Mô tả SEO thử nghiệm");
        ctx.setVariable("ogImg", "/images/placeholders/banner-1.svg");
        ctx.setVariable("SUCCESS_MESSAGE", "Thao tác thành công");

        String html = templateEngine.process(childTemplate, ctx);

        assertTrue(html.contains("<title>Trang chủ | Moot Court Club</title>"));
        assertTrue(html.contains("name=\"description\""));
        assertTrue(html.contains("property=\"og:image\""));
        assertTrue(html.contains("Trang chủ"));
        assertTrue(html.contains("Tin tức"));
        assertTrue(html.contains("Thao tác thành công"));
        assertTrue(html.contains("/js/main.js"));
    }

    @Test
    void publicLayout_shouldHandleNullMetaDescriptionAndOgImageSafely() {
        String childTemplate = """
                <!DOCTYPE html>
                <html lang="vi" xmlns:th="http://www.thymeleaf.org"
                      th:replace="~{fragments/public_layout :: layout(null, null, '', ~{::section})}">
                <body>
                <section><p>Trang không có SEO phụ</p></section>
                </body>
                </html>
                """;

        String html = templateEngine.process(childTemplate, newWebContext());

        assertTrue(html.contains("<title>Moot Court Club</title>"));
        assertFalse(html.contains("name=\"description\""));
        assertFalse(html.contains("property=\"og:description\""));
        assertFalse(html.contains("property=\"og:image\""));
        assertTrue(html.contains("Trang không có SEO phụ"));
    }

    @Test
    void adminLayout_shouldRenderCmsNavAndLogoutForm() {
        String childTemplate = """
                <!DOCTYPE html>
                <html lang="vi" xmlns:th="http://www.thymeleaf.org"
                      th:replace="~{fragments/admin_layout :: layout('Dashboard', ~{::section})}">
                <body>
                <section><h1>Bảng điều khiển</h1></section>
                </body>
                </html>
                """;

        WebContext ctx = newWebContext();
        ctx.setVariable("ERROR_MESSAGE", "Thông báo lỗi mẫu");

        String html = templateEngine.process(childTemplate, ctx);

        assertTrue(html.contains("<title>Dashboard | CMS Moot Court Club</title>"));
        assertTrue(html.contains("action=\"/admin/logout\""));
        assertTrue(html.contains("method=\"post\""));
        assertTrue(html.contains("Thư viện ảnh"));
        assertTrue(html.contains("Thông báo lỗi mẫu"));
        assertTrue(html.contains("/js/main.js"));
    }

    @Test
    void headerAndFooterFragments_shouldParseIndependently() {
        String headerHtml = templateEngine.process("fragments/header", Set.of("siteHeader"), newWebContext());
        String footerHtml = templateEngine.process("fragments/footer", Set.of("siteFooter"), newWebContext());

        // Chưa có menu: vẫn còn mục Trang chủ và ô tìm kiếm
        assertTrue(headerHtml.contains("Trang chủ"));
        assertTrue(headerHtml.contains("role=\"search\""));
        assertFalse(headerHtml.contains("aria-current=\"page\""));
        assertTrue(footerHtml.contains("Moot Court Club"));

        WebContext activeHeaderCtx = newWebContext();
        activeHeaderCtx.setVariable("menu", sampleMenu());
        activeHeaderCtx.setVariable("SUCCESS_MESSAGE", "Thao tác thành công");
        activeHeaderCtx.setVariable("hideHeaderFlash", Boolean.TRUE);
        String activeHeaderHtml = templateEngine.process("fragments/header", Set.of("siteHeader"), activeHeaderCtx);
        assertTrue(activeHeaderHtml.contains("aria-current=\"page\""));
        assertTrue(activeHeaderHtml.contains("Ban chủ nhiệm"));
        assertTrue(activeHeaderHtml.contains("aria-controls=\"menu-1\""));
        // QA-08: tên mục menu được thoát HTML, link mở tab mới kèm rel an toàn
        assertFalse(activeHeaderHtml.contains("<img src=x"));
        assertTrue(activeHeaderHtml.contains("&lt;img src=x"));
        assertTrue(activeHeaderHtml.contains("rel=\"noopener noreferrer\""));
        assertFalse(activeHeaderHtml.contains("Thao tác thành công"));
    }

    private MenuViewResponse sampleMenu() {
        MenuNodeResponse child = MenuNodeResponse.builder().id(2).title("Ban chủ nhiệm").url("/ban-chu-nhiem").level(2).build();
        MenuNodeResponse group = MenuNodeResponse.builder().id(1).title("Giới thiệu").level(1).children(List.of(child)).build();
        MenuNodeResponse evil = MenuNodeResponse.builder().id(3).title("<img src=x onerror=alert(1)>")
                .url("https://example.com").openInNewTab(true).level(1).build();
        return MenuViewResponse.builder().items(List.of(group, evil)).currentId(2).trailIds(Set.of(1)).build();
    }

    @Test
    void error404_shouldRenderWithVariablesAndFallbackSafely() {
        WebContext ctx = newWebContext();
        ctx.setVariable("statusCode", 404);
        ctx.setVariable("errorMessage", "Nội dung yêu cầu không tìm thấy");

        String htmlWithVars = templateEngine.process("error/404", ctx);
        assertTrue(htmlWithVars.contains("404 - Không tìm thấy trang"));
        assertTrue(htmlWithVars.contains("Nội dung yêu cầu không tìm thấy"));
        assertTrue(htmlWithVars.contains("/css/global.css"));
        assertTrue(htmlWithVars.contains("Quay về Trang chủ"));

        // Fallback an toàn khi context rỗng (ví dụ BasicErrorController)
        String htmlEmpty = templateEngine.process("error/404", newWebContext());
        assertTrue(htmlEmpty.contains("404 - Không tìm thấy trang"));
        assertTrue(htmlEmpty.contains("Nội dung yêu cầu không tồn tại hoặc đã được di chuyển."));
        assertTrue(htmlEmpty.contains("Quay về Trang chủ"));
    }

    @Test
    void error500_shouldRenderWithVariablesAndFallbackSafely() {
        WebContext ctx = newWebContext();
        ctx.setVariable("statusCode", 500);
        ctx.setVariable("errorMessage", "Sự cố máy chủ không mong muốn");

        String htmlWithVars = templateEngine.process("error/500", ctx);
        assertTrue(htmlWithVars.contains("500 - Lỗi máy chủ nội bộ"));
        assertTrue(htmlWithVars.contains("Sự cố máy chủ không mong muốn"));
        assertTrue(htmlWithVars.contains("/css/global.css"));
        assertTrue(htmlWithVars.contains("Quay về Trang chủ"));
        assertTrue(htmlWithVars.contains("/lien-he"));

        // Fallback an toàn khi context rỗng
        String htmlEmpty = templateEngine.process("error/500", newWebContext());
        assertTrue(htmlEmpty.contains("500 - Lỗi máy chủ nội bộ"));
        assertTrue(htmlEmpty.contains("Hệ thống đang gặp sự cố tạm thời. Vui lòng thử lại sau."));
        assertTrue(htmlEmpty.contains("Quay về Trang chủ"));
        assertTrue(htmlEmpty.contains("/lien-he"));
    }

    @Test
    void error403_shouldRenderWithVariablesAndFallbackSafely() {
        WebContext ctx = newWebContext();
        ctx.setVariable("statusCode", 403);
        ctx.setVariable("errorMessage", "Bạn không có quyền truy cập");

        String htmlWithVars = templateEngine.process("error/403", ctx);
        assertTrue(htmlWithVars.contains("403 - Truy cập bị từ chối"));
        assertTrue(htmlWithVars.contains("Bạn không có quyền truy cập"));
        assertTrue(htmlWithVars.contains("/css/global.css"));
        assertTrue(htmlWithVars.contains("Quay về Trang chủ"));

        String htmlEmpty = templateEngine.process("error/403", newWebContext());
        assertTrue(htmlEmpty.contains("403 - Truy cập bị từ chối"));
        assertTrue(htmlEmpty.contains("Quay về Trang chủ"));
    }
}
