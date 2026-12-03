package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.AchievementResponse;
import com.mootcourtclub.web.dto.portal.BannerResponse;
import com.mootcourtclub.web.dto.portal.ClubInfoResponse;
import com.mootcourtclub.web.dto.portal.ExecutiveMemberResponse;
import com.mootcourtclub.web.entity.Achievement;
import com.mootcourtclub.web.entity.Banner;
import com.mootcourtclub.web.entity.ClubSetting;
import com.mootcourtclub.web.entity.ExecutiveMember;
import com.mootcourtclub.web.repository.AchievementRepository;
import com.mootcourtclub.web.repository.BannerRepository;
import com.mootcourtclub.web.repository.ClubSettingRepository;
import com.mootcourtclub.web.repository.ExecutiveMemberRepository;
import com.mootcourtclub.web.util.PortalConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Service managing public club information including banners, executive committee,
 * achievements, and general club settings.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClubInfoService {

    private final BannerRepository bannerRepository;
    private final ExecutiveMemberRepository executiveMemberRepository;
    private final AchievementRepository achievementRepository;
    private final ClubSettingRepository clubSettingRepository;

    /**
     * Retrieves active banners for the public portal (up to 5 items, ordered by displayOrder asc, id asc).
     *
     * @return list of active banner responses
     */
    public List<BannerResponse> getActiveBanners() {
        return bannerRepository.findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(this::toBannerResponse)
                .toList();
    }

    /**
     * Retrieves active executive committee members for the public portal.
     *
     * @return list of active executive member responses ordered by displayOrder asc, id asc
     */
    public List<ExecutiveMemberResponse> getActiveMembers() {
        return executiveMemberRepository.findByIsActiveTrueOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(this::toExecutiveMemberResponse)
                .toList();
    }

    /**
     * Retrieves achievements for the public portal.
     * Note: In AchievementRepository, achievedYear is stored as a String column,
     * so ordering follows lexicographical string comparison in database queries.
     *
     * @return list of achievement responses ordered by achievedYear desc, displayOrder asc, id desc
     */
    public List<AchievementResponse> getAchievements() {
        return achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc()
                .stream()
                .map(this::toAchievementResponse)
                .toList();
    }

    /**
     * Retrieves and groups the core club settings into a unified response.
     * Missing keys or null values fall back safely to empty strings.
     *
     * @return club information response
     */
    public ClubInfoResponse getClubInfo() {
        List<ClubSetting> settingEntities = clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS);
        Map<String, String> settings = new HashMap<>();
        for (ClubSetting setting : settingEntities) {
            if (setting != null && setting.getSettingKey() != null) {
                settings.put(setting.getSettingKey(), setting.getSettingValue());
            }
        }

        return ClubInfoResponse.builder()
                .clubName(getSettingValueOrDefault(settings, PortalConstants.KEY_CLUB_NAME))
                .schoolName(getSettingValueOrDefault(settings, PortalConstants.KEY_CLUB_SCHOOL_NAME))
                .slogan(getSettingValueOrDefault(settings, PortalConstants.KEY_CLUB_SLOGAN))
                .clubShortIntro(getSettingValueOrDefault(settings, PortalConstants.KEY_CLUB_SHORT_INTRO))
                .aboutUsHtml(getSettingValueOrDefault(settings, PortalConstants.KEY_ABOUT_US_HTML))
                .contactEmail(getSettingValueOrDefault(settings, PortalConstants.KEY_CONTACT_EMAIL))
                .contactFacebook(getSettingValueOrDefault(settings, PortalConstants.KEY_CONTACT_FACEBOOK))
                .contactAddress(getSettingValueOrDefault(settings, PortalConstants.KEY_CONTACT_ADDRESS))
                .build();
    }

    private BannerResponse toBannerResponse(Banner banner) {
        return BannerResponse.builder()
                .id(banner.getId())
                .title(banner.getTitle())
                .subtitle(banner.getSubtitle())
                .imageUrl(banner.getImageUrl())
                .targetUrl(banner.getTargetUrl())
                .build();
    }

    private ExecutiveMemberResponse toExecutiveMemberResponse(ExecutiveMember member) {
        return ExecutiveMemberResponse.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .roleTitle(member.getRoleTitle())
                .term(member.getTerm())
                .avatarUrl(member.getAvatarUrl())
                .bio(member.getBio())
                .initials(extractInitials(member.getFullName()))
                .build();
    }

    private String extractInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "";
        }
        String[] parts = fullName.trim().split("\\s+");
        Locale viLocale = Locale.forLanguageTag("vi-VN");
        if (parts.length == 1) {
            return firstCodePointUpper(parts[0], viLocale);
        }
        return firstCodePointUpper(parts[0], viLocale)
                + firstCodePointUpper(parts[parts.length - 1], viLocale);
    }

    private String firstCodePointUpper(String word, Locale locale) {
        if (word == null || word.isEmpty()) {
            return "";
        }
        int cp = word.codePointAt(0);
        return new String(Character.toChars(cp)).toUpperCase(locale);
    }

    private AchievementResponse toAchievementResponse(Achievement achievement) {
        return AchievementResponse.builder()
                .id(achievement.getId())
                .title(achievement.getTitle())
                .achievedYear(achievement.getAchievedYear())
                .description(achievement.getDescription())
                .imageUrl(achievement.getImageUrl())
                .build();
    }

    private String getSettingValueOrDefault(Map<String, String> settings, String key) {
        return Objects.requireNonNullElse(settings.get(key), "");
    }
}
