package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ClubSettingsUpdateRequest;
import com.mootcourtclub.web.entity.ClubSetting;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ClubSettingRepository;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.PortalConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClubSettingsAdminServiceTest {

    @Mock
    private ClubSettingRepository clubSettingRepository;

    @InjectMocks
    private ClubSettingsAdminService settingsAdminService;

    @Test
    void getSettingsForm_whenAllKeysExist_shouldMapAllFields() {
        List<ClubSetting> entities = List.of(
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_NAME).settingValue("Moot Court Club").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CLUB_SHORT_INTRO).settingValue("Giới thiệu ngắn").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_ABOUT_US_HTML).settingValue("<p>Về chúng tôi</p>").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_EMAIL).settingValue("contact@clb.vn").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_FACEBOOK).settingValue("https://facebook.com/clb").build(),
                ClubSetting.builder().settingKey(PortalConstants.KEY_CONTACT_ADDRESS).settingValue("Phòng 101").build()
        );
        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS)).thenReturn(entities);

        ClubSettingsUpdateRequest form = settingsAdminService.getSettingsForm();

        assertNotNull(form);
        assertEquals("Moot Court Club", form.getClubName());
        assertEquals("Giới thiệu ngắn", form.getClubShortIntro());
        assertEquals("<p>Về chúng tôi</p>", form.getAboutUsHtml());
        assertEquals("contact@clb.vn", form.getContactEmail());
        assertEquals("https://facebook.com/clb", form.getContactFacebook());
        assertEquals("Phòng 101", form.getContactAddress());
    }

    @Test
    void getSettingsForm_whenSettingsEmpty_shouldFallbackSafelyToEmptyStrings() {
        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS)).thenReturn(List.of());

        ClubSettingsUpdateRequest form = settingsAdminService.getSettingsForm();

        assertNotNull(form);
        assertEquals("", form.getClubName());
        assertEquals("", form.getSchoolName());
        assertEquals("", form.getSlogan());
        assertEquals("", form.getClubShortIntro());
        assertEquals("", form.getAboutUsHtml());
        assertEquals("", form.getContactEmail());
        assertEquals("", form.getContactFacebook());
        assertEquals("", form.getContactAddress());
    }

    @Test
    void updateSettings_whenValidData_shouldUpsertAndSanitizeHtml() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("Moot Court Club")
                .clubShortIntro("Giới thiệu ngắn")
                .aboutUsHtml("<p>Giới thiệu <script>alert('xss')</script> chi tiết</p>")
                .contactEmail("contact@mootcourtclub.edu.vn")
                .contactFacebook("https://www.facebook.com/mootcourtclub")
                .contactAddress("Phòng CLB")
                .build();

        ClubSetting existingName = ClubSetting.builder()
                .settingKey(PortalConstants.KEY_CLUB_NAME)
                .settingValue("Tên cũ")
                .build();
        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS))
                .thenReturn(List.of(existingName));

        settingsAdminService.updateSettings(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ClubSetting>> captor = ArgumentCaptor.forClass(List.class);
        verify(clubSettingRepository).saveAll(captor.capture());

        List<ClubSetting> saved = captor.getValue();
        assertEquals(8, saved.size());

        for (ClubSetting setting : saved) {
            if (PortalConstants.KEY_CLUB_NAME.equals(setting.getSettingKey())) {
                assertEquals("Moot Court Club", setting.getSettingValue());
            } else if (PortalConstants.KEY_ABOUT_US_HTML.equals(setting.getSettingKey())) {
                assertFalse(setting.getSettingValue().contains("<script>"));
                assertTrue(setting.getSettingValue().contains("Giới thiệu"));
            } else if (PortalConstants.KEY_CONTACT_EMAIL.equals(setting.getSettingKey())) {
                assertEquals("contact@mootcourtclub.edu.vn", setting.getSettingValue());
            } else if (PortalConstants.KEY_CONTACT_FACEBOOK.equals(setting.getSettingKey())) {
                assertEquals("https://www.facebook.com/mootcourtclub", setting.getSettingValue());
            }
        }
    }

    @Test
    void updateSettings_whenClubNameBlank_shouldThrowException() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("   ")
                .build();

        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(request));
        assertEquals(CommonConstants.E_INVALID_LENGTH, ex.getErrorCode());
    }

    @Test
    void updateSettings_whenClubNameTooLong_shouldThrowException() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("A".repeat(201))
                .build();

        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(request));
        assertEquals(CommonConstants.E_INVALID_LENGTH, ex.getErrorCode());
    }

    @Test
    void updateSettings_shouldTrimAndSaveSchoolNameAndSlogan() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("CLB Luật")
                .schoolName("  Trường Đại học Luật  ")
                .slogan("Let Moot lead the way you grow!")
                .build();
        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS)).thenReturn(List.of());

        settingsAdminService.updateSettings(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ClubSetting>> captor = ArgumentCaptor.forClass(List.class);
        verify(clubSettingRepository).saveAll(captor.capture());
        Map<String, String> saved = captor.getValue().stream()
                .collect(Collectors.toMap(ClubSetting::getSettingKey, ClubSetting::getSettingValue));
        assertEquals("Trường Đại học Luật", saved.get(PortalConstants.KEY_CLUB_SCHOOL_NAME));
        assertEquals("Let Moot lead the way you grow!", saved.get(PortalConstants.KEY_CLUB_SLOGAN));
    }

    @Test
    void updateSettings_whenSchoolNameTooLong_shouldThrowException() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("CLB Luật")
                .schoolName("A".repeat(201))
                .build();

        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(request));
        assertEquals(CommonConstants.E_INVALID_LENGTH, ex.getErrorCode());
    }

    @Test
    void updateSettings_whenInvalidEmail_shouldThrowException() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("CLB Luật")
                .contactEmail("email-khong-hop-le")
                .build();

        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(request));
        assertEquals(CommonConstants.E_INVALID_EMAIL, ex.getErrorCode());
    }

    @Test
    void updateSettings_whenUnsafeFacebookUrl_shouldThrowException() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("CLB Luật")
                .contactFacebook("javascript:alert(1)")
                .build();

        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(request));
        assertEquals(CommonConstants.E_INVALID_URL, ex.getErrorCode());
    }

    @Test
    void updateSettings_whenNullRequest_shouldThrowException() {
        AppException ex = assertThrows(AppException.class, () -> settingsAdminService.updateSettings(null));
        assertEquals(CommonConstants.E_VALIDATION_FAILED, ex.getErrorCode());
    }

    @Test
    void updateSettings_whenOptionalFieldsNull_shouldSaveCleanStrings() {
        ClubSettingsUpdateRequest request = ClubSettingsUpdateRequest.builder()
                .clubName("CLB Luật")
                .build();

        when(clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS)).thenReturn(List.of());

        settingsAdminService.updateSettings(request);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ClubSetting>> captor = ArgumentCaptor.forClass(List.class);
        verify(clubSettingRepository).saveAll(captor.capture());

        List<ClubSetting> saved = captor.getValue();
        assertEquals(8, saved.size());

        for (ClubSetting setting : saved) {
            if (!PortalConstants.KEY_CLUB_NAME.equals(setting.getSettingKey())) {
                assertEquals("", setting.getSettingValue());
            }
        }
    }
}
