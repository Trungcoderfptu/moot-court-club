package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.service.portal.ClubInfoService;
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
     * Resolves active navigation menu key for portal pages to drive {@code aria-current="page"}.
     *
     * @param request current HTTP request
     * @return menu key (home, about, members, achievements, articles, contact) or empty string
     */
    @ModelAttribute("activeMenu")
    public String populateActiveMenu(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = (contextPath != null && !contextPath.isEmpty() && uri != null && uri.startsWith(contextPath))
                ? uri.substring(contextPath.length())
                : (uri != null ? uri : "");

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
}
