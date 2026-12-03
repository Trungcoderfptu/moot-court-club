package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.dto.portal.MenuViewResponse;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import com.mootcourtclub.web.service.portal.MenuPublicService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Controller advice that automatically binds common club information
 * to the Model for all portal view controllers.
 */
@ControllerAdvice(basePackages = "com.mootcourtclub.web.controller.view.portal")
@RequiredArgsConstructor
public class PortalLayoutModelAdvice {

    private final ObjectProvider<ClubInfoService> clubInfoServiceProvider;
    private final ObjectProvider<MenuPublicService> menuPublicServiceProvider;

    /**
     * Populates general club information into the model under the attribute "clubInfo".
     *
     * @return unified club information response, or null if service is not available
     */
    @ModelAttribute("clubInfo")
    public ClubInfoResponse populateClubInfo() {
        ClubInfoService clubInfoService = clubInfoServiceProvider.getIfAvailable();
        return clubInfoService != null ? clubInfoService.getClubInfo() : null;
    }

    /**
     * Menu điều hướng động (FR-01.06): cây mục, mục đang mở và breadcrumb theo đường dẫn.
     *
     * @param request current HTTP request
     * @return menu view, empty if the service is not available
     */
    @ModelAttribute("menu")
    public MenuViewResponse populateMenu(HttpServletRequest request) {
        MenuPublicService menuPublicService = menuPublicServiceProvider.getIfAvailable();
        if (menuPublicService == null) {
            return MenuViewResponse.empty();
        }
        return menuPublicService.buildView(menuPublicService.getMenuTree(), resolvePath(request));
    }

    /**
     * Resolves active navigation menu key for portal pages.
     *
     * @param request current HTTP request
     * @return menu key (home, about, members, achievements, articles, contact) or empty string
     */
    @ModelAttribute("activeMenu")
    public String populateActiveMenu(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String path = resolvePath(request);
        if ("/".equals(path) || path.isEmpty()) {
            return "home";
        }
        if (path.startsWith("/ve-chung-toi")) {
            return "about";
        }
        if (path.startsWith("/ban-chu-nhiem")) {
            return "members";
        }
        if (path.startsWith("/thanh-tuu")) {
            return "achievements";
        }
        if (path.startsWith("/tin-tuc") || path.startsWith("/danh-muc") || path.startsWith("/the")) {
            return "articles";
        }
        if (path.startsWith("/lien-he")) {
            return "contact";
        }
        return "";
    }

    private String resolvePath(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (uri == null) {
            return "";
        }
        return contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)
                ? uri.substring(contextPath.length())
                : uri;
    }
}
