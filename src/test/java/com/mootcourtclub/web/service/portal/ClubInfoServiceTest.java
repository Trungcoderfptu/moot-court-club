package com.mootcourtclub.web.service.portal;

import com.mootcourtclub.web.dto.portal.AchievementResponse;
import com.mootcourtclub.web.dto.portal.AchievementYearGroupResponse;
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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClubInfoServiceTest {

    @Mock
    private BannerRepository bannerRepository;

    @Mock
    private ExecutiveMemberRepository executiveMemberRepository;

    @Mock
    private AchievementRepository achievementRepository;

    @Mock
    private ClubSettingRepository clubSettingRepository;

    @InjectMocks
    private ClubInfoService clubInfoService;

    @Test
    void getActiveBanners_shouldReturnMappedListInOrder_whenBannersExist() {
        Banner banner1 = Banner.builder()
                .id(1)
                .title("Annual Moot Court Workshop")
                .subtitle("Sharpen advocacy skills")
                .imageUrl("/images/placeholders/banner-1.svg")
                .targetUrl("/about-us")
                .displayOrder(1)
                .isActive(true)
                .build();

        Banner banner2 = Banner.builder()
                .id(2)
                .title("Case Briefing Masterclass")
                .subtitle(null)
                .imageUrl("/images/placeholders/banner-2.svg")
                .targetUrl(null)
                .displayOrder(2)
                .isActive(true)
                .build();

        when(bannerRepository.findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc())
                .thenReturn(List.of(banner1, banner2));

        List<BannerResponse> result = clubInfoService.getActiveBanners();

        assertEquals(2, result.size());

        BannerResponse first = result.get(0);
        assertEquals(1, first.getId());
        assertEquals("Annual Moot Court Workshop", first.getTitle());
        assertEquals("Sharpen advocacy skills", first.getSubtitle());
        assertEquals("/images/placeholders/banner-1.svg", first.getImageUrl());
        assertEquals("/about-us", first.getTargetUrl());

        BannerResponse second = result.get(1);
        assertEquals(2, second.getId());
        assertEquals("Case Briefing Masterclass", second.getTitle());
        assertNull(second.getSubtitle());
        assertEquals("/images/placeholders/banner-2.svg", second.getImageUrl());
        assertNull(second.getTargetUrl());

        verify(bannerRepository).findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc();
    }

    @Test
    void getActiveBanners_shouldReturnEmptyList_whenNoActiveBanners() {
        when(bannerRepository.findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc())
                .thenReturn(List.of());

        List<BannerResponse> result = clubInfoService.getActiveBanners();

        assertTrue(result.isEmpty());
        verify(bannerRepository).findTop5ByIsActiveTrueOrderByDisplayOrderAscIdAsc();
    }

    @Test
    void getActiveMembers_shouldReturnMappedListInOrder_whenMembersExist() {
        ExecutiveMember member1 = ExecutiveMember.builder()
                .id(10)
                .fullName("Nguyen Van A")
                .roleTitle("President")
                .term("2025 - 2026")
                .avatarUrl("/images/placeholders/member-1.svg")
                .bio("Academic lead and moot coordinator.")
                .displayOrder(1)
                .isActive(true)
                .build();

        ExecutiveMember member2 = ExecutiveMember.builder()
                .id(11)
                .fullName("Tran Thi B")
                .roleTitle("Vice President")
                .term("2025 - 2026")
                .avatarUrl(null)
                .bio(null)
                .displayOrder(2)
                .isActive(true)
                .build();

        when(executiveMemberRepository.findByIsActiveTrueOrderByDisplayOrderAscIdAsc())
                .thenReturn(List.of(member1, member2));

        List<ExecutiveMemberResponse> result = clubInfoService.getActiveMembers();

        assertEquals(2, result.size());

        ExecutiveMemberResponse first = result.get(0);
        assertEquals(10, first.getId());
        assertEquals("Nguyen Van A", first.getFullName());
        assertEquals("President", first.getRoleTitle());
        assertEquals("2025 - 2026", first.getTerm());
        assertEquals("/images/placeholders/member-1.svg", first.getAvatarUrl());
        assertEquals("Academic lead and moot coordinator.", first.getBio());

        ExecutiveMemberResponse second = result.get(1);
        assertEquals(11, second.getId());
        assertEquals("Tran Thi B", second.getFullName());
        assertEquals("Vice President", second.getRoleTitle());
        assertEquals("2025 - 2026", second.getTerm());
        assertNull(second.getAvatarUrl());
        assertNull(second.getBio());

        verify(executiveMemberRepository).findByIsActiveTrueOrderByDisplayOrderAscIdAsc();
    }

    @Test
    void getActiveMembers_shouldReturnEmptyList_whenNoActiveMembers() {
        when(executiveMemberRepository.findByIsActiveTrueOrderByDisplayOrderAscIdAsc())
                .thenReturn(List.of());

        List<ExecutiveMemberResponse> result = clubInfoService.getActiveMembers();

        assertTrue(result.isEmpty());
        verify(executiveMemberRepository).findByIsActiveTrueOrderByDisplayOrderAscIdAsc();
    }

    @Test
    void getAchievements_shouldReturnMappedListInOrder_whenAchievementsExist() {
        Achievement ach1 = Achievement.builder()
                .id(20)
                .title("National Moot Champion")
                .achievedYear("2026")
                .description("First prize in oral advocacy rounds.")
                .imageUrl("/images/placeholders/achievement-1.svg")
                .displayOrder(1)
                .build();

        Achievement ach2 = Achievement.builder()
                .id(21)
                .title("Outstanding Legal Society")
                .achievedYear("2025")
                .description(null)
                .imageUrl(null)
                .displayOrder(2)
                .build();

        when(achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc())
                .thenReturn(List.of(ach1, ach2));

        List<AchievementResponse> result = clubInfoService.getAchievements();

        assertEquals(2, result.size());

        AchievementResponse first = result.get(0);
        assertEquals(20, first.getId());
        assertEquals("National Moot Champion", first.getTitle());
        assertEquals("2026", first.getAchievedYear());
        assertEquals("First prize in oral advocacy rounds.", first.getDescription());
        assertEquals("/images/placeholders/achievement-1.svg", first.getImageUrl());

        AchievementResponse second = result.get(1);
        assertEquals(21, second.getId());
        assertEquals("Outstanding Legal Society", second.getTitle());
        assertEquals("2025", second.getAchievedYear());
        assertNull(second.getDescription());
        assertNull(second.getImageUrl());

        verify(achievementRepository).findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc();
    }

    @Test
    void getAchievements_shouldReturnEmptyList_whenNoAchievements() {
        when(achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc())
                .thenReturn(List.of());

        List<AchievementResponse> result = clubInfoService.getAchievements();

        assertTrue(result.isEmpty());
        verify(achievementRepository).findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc();
    }

    @Test
    void getClubInfo_shouldMapAllKeys_whenAllSettingsPresent() {
        List<ClubSetting> settings = List.of(
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_NAME).settingValue("Moot Court Club").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_SCHOOL_NAME).settingValue("University of Law").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_SLOGAN).settingValue("Let Moot lead the way").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_SHORT_INTRO).settingValue("Academic club for law students").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_ABOUT_US_HTML).settingValue("<h2>About</h2><p>Overview</p>").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_EMAIL).settingValue("contact@mootcourtclub.edu.vn").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_FACEBOOK).settingValue("https://facebook.com/mootcourtclub").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_ADDRESS).settingValue("Club Room, Faculty of Law").build()
        );

        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS))
                .thenReturn(settings);

        ClubInfoResponse result = clubInfoService.getClubInfo();

        assertEquals("Moot Court Club", result.getClubName());
        assertEquals("University of Law", result.getSchoolName());
        assertEquals("Let Moot lead the way", result.getSlogan());
        assertEquals("Academic club for law students", result.getClubShortIntro());
        assertEquals("<h2>About</h2><p>Overview</p>", result.getAboutUsHtml());
        assertEquals("contact@mootcourtclub.edu.vn", result.getContactEmail());
        assertEquals("https://facebook.com/mootcourtclub", result.getContactFacebook());
        assertEquals("Club Room, Faculty of Law", result.getContactAddress());

        verify(clubSettingRepository).findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS);
    }

    @Test
    void getClubInfo_shouldFallbackToEmptyString_whenSettingsMissingOrNull() {
        List<ClubSetting> partialSettings = List.of(
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_NAME).settingValue(null).build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_SHORT_INTRO).settingValue("Only short intro available").build()
        );

        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS))
                .thenReturn(partialSettings);

        ClubInfoResponse result = clubInfoService.getClubInfo();

        assertEquals("", result.getClubName());
        assertEquals("", result.getSchoolName());
        assertEquals("", result.getSlogan());
        assertEquals("Only short intro available", result.getClubShortIntro());
        assertEquals("", result.getAboutUsHtml());
        assertEquals("", result.getContactEmail());
        assertEquals("", result.getContactFacebook());
        assertEquals("", result.getContactAddress());

        verify(clubSettingRepository).findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS);
    }

    @Test
    void getActiveMembers_shouldComputeVietnameseInitialsCorrectly() {
        ExecutiveMember multiWord = ExecutiveMember.builder()
                .id(1)
                .fullName("Đặng Quang Huy")
                .roleTitle("Trưởng ban Truyền thông")
                .term("2025 - 2026")
                .isActive(true)
                .build();
        ExecutiveMember singleWord = ExecutiveMember.builder()
                .id(2)
                .fullName("  Nam ")
                .roleTitle("Thành viên")
                .term("2025 - 2026")
                .isActive(true)
                .build();

        when(executiveMemberRepository.findByIsActiveTrueOrderByDisplayOrderAscIdAsc())
                .thenReturn(List.of(multiWord, singleWord));

        List<ExecutiveMemberResponse> result = clubInfoService.getActiveMembers();

        assertEquals("ĐH", result.get(0).getInitials());
        assertEquals("N", result.get(1).getInitials());
    }

    @Test
    void achievementYearGroupFromList_shouldGroupPreservingOrder() {
        AchievementResponse a1 = AchievementResponse.builder().id(1).title("A1").achievedYear("2026").build();
        AchievementResponse a2 = AchievementResponse.builder().id(2).title("A2").achievedYear("2026").build();
        AchievementResponse a3 = AchievementResponse.builder().id(3).title("A3").achievedYear("2025").build();

        List<AchievementYearGroupResponse> groups = AchievementYearGroupResponse.fromList(List.of(a1, a2, a3));

        assertEquals(2, groups.size());
        assertEquals("2026", groups.get(0).getYear());
        assertEquals(2, groups.get(0).getItems().size());
        assertEquals("2025", groups.get(1).getYear());
        assertEquals(1, groups.get(1).getItems().size());
    }
}
