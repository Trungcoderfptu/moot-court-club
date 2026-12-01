package com.mootcourtclub.web.controller.view.portal;

import com.mootcourtclub.web.dto.portal.AchievementResponse;
import com.mootcourtclub.web.dto.portal.AchievementYearGroupResponse;
import com.mootcourtclub.web.service.portal.ArticlePublicService;
import com.mootcourtclub.web.service.portal.ClubInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Controller for public club information pages (Home, About Us, Executive Committee,
 * Achievements, and Contact).
 */
@Controller
@RequiredArgsConstructor
public class PublicClubController {

    private static final String VIEW_HOME = "public/home";
    private static final String VIEW_ABOUT = "public/about";
    private static final String VIEW_MEMBERS = "public/members";
    private static final String VIEW_ACHIEVEMENTS = "public/achievements";
    private static final String VIEW_CONTACT = "public/contact";

    private final ClubInfoService clubInfoService;
    private final ArticlePublicService articlePublicService;

    /**
     * Displays the public home page with active hero banners, featured news, latest news, and club overview.
     *
     * @param model the UI model
     * @return home view name
     */
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("banners", clubInfoService.getActiveBanners());
        model.addAttribute("featuredArticles", articlePublicService.getFeaturedArticles());
        model.addAttribute("latestArticles", articlePublicService.getLatestArticles());
        return VIEW_HOME;
    }

    /**
     * Displays the About Us page with formatted introduction content.
     *
     * @return about view name
     */
    @GetMapping("/ve-chung-toi")
    public String aboutUs() {
        return VIEW_ABOUT;
    }

    /**
     * Displays the Executive Committee page listing active members.
     *
     * @param model the UI model
     * @return members view name
     */
    @GetMapping("/ban-chu-nhiem")
    public String members(Model model) {
        model.addAttribute("members", clubInfoService.getActiveMembers());
        return VIEW_MEMBERS;
    }

    /**
     * Displays the Achievements page in chronological order.
     *
     * @param model the UI model
     * @return achievements view name
     */
    @GetMapping("/thanh-tuu")
    public String achievements(Model model) {
        List<AchievementResponse> achievements = clubInfoService.getAchievements();
        model.addAttribute("achievements", achievements);
        model.addAttribute("achievementGroups", AchievementYearGroupResponse.fromList(achievements));
        return VIEW_ACHIEVEMENTS;
    }

    /**
     * Displays the Contact information page.
     *
     * @return contact view name
     */
    @GetMapping("/lien-he")
    public String contact() {
        return VIEW_CONTACT;
    }
}
