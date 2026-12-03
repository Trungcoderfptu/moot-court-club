package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ClubSettingsUpdateRequest;
import com.mootcourtclub.web.entity.ClubSetting;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ClubSettingRepository;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.HtmlSanitizerUtil;
import com.mootcourtclub.web.util.PortalConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubSettingsAdminService {

    private static final int MAX_CLUB_NAME_LENGTH = 200;
    private static final int MAX_SCHOOL_NAME_LENGTH = 200;
    private static final int MAX_SLOGAN_LENGTH = 200;
    private static final int MAX_SHORT_INTRO_LENGTH = 1000;
    private static final int MAX_EMAIL_LENGTH = 100;
    private static final int MAX_FACEBOOK_URL_LENGTH = 500;
    private static final int MAX_ADDRESS_LENGTH = 500;

    private final ClubSettingRepository clubSettingRepository;

    @Transactional(readOnly = true)
    public ClubSettingsUpdateRequest getSettingsForm() {
        List<ClubSetting> settingEntities = clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS);
        Map<String, String> settings = new HashMap<>();
        for (ClubSetting setting : settingEntities) {
            if (setting != null && setting.getSettingKey() != null) {
                settings.put(setting.getSettingKey(), setting.getSettingValue());
            }
        }

        return ClubSettingsUpdateRequest.builder()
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

    @Transactional
    public void updateSettings(ClubSettingsUpdateRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }

        Validator.validateLength(request.getClubName(), 1, MAX_CLUB_NAME_LENGTH, CommonConstants.E_INVALID_LENGTH);

        validateOptionalLength(request.getSchoolName(), MAX_SCHOOL_NAME_LENGTH);
        validateOptionalLength(request.getSlogan(), MAX_SLOGAN_LENGTH);

        if (request.getClubShortIntro() != null && request.getClubShortIntro().trim().length() > MAX_SHORT_INTRO_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_SHORT_INTRO_LENGTH);
        }

        if (request.getContactEmail() != null && !request.getContactEmail().trim().isEmpty()) {
            if (request.getContactEmail().trim().length() > MAX_EMAIL_LENGTH) {
                throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_EMAIL_LENGTH);
            }
            Validator.validateRequiredEmail(request.getContactEmail(), CommonConstants.E_INVALID_EMAIL);
        }

        if (request.getContactFacebook() != null && !request.getContactFacebook().trim().isEmpty()) {
            if (request.getContactFacebook().trim().length() > MAX_FACEBOOK_URL_LENGTH) {
                throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_FACEBOOK_URL_LENGTH);
            }
            Validator.validateSafeUrl(request.getContactFacebook(), CommonConstants.E_INVALID_URL);
        }

        if (request.getContactAddress() != null && request.getContactAddress().trim().length() > MAX_ADDRESS_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_ADDRESS_LENGTH);
        }

        String sanitizedAboutUs = HtmlSanitizerUtil.sanitize(request.getAboutUsHtml());

        Map<String, String> targetValues = new HashMap<>();
        targetValues.put(PortalConstants.KEY_CLUB_NAME, request.getClubName().trim());
        targetValues.put(PortalConstants.KEY_CLUB_SCHOOL_NAME, normalizeNullable(request.getSchoolName()));
        targetValues.put(PortalConstants.KEY_CLUB_SLOGAN, normalizeNullable(request.getSlogan()));
        targetValues.put(PortalConstants.KEY_CLUB_SHORT_INTRO, normalizeNullable(request.getClubShortIntro()));
        targetValues.put(PortalConstants.KEY_ABOUT_US_HTML, normalizeNullable(sanitizedAboutUs));
        targetValues.put(PortalConstants.KEY_CONTACT_EMAIL, normalizeNullable(request.getContactEmail()));
        targetValues.put(PortalConstants.KEY_CONTACT_FACEBOOK, normalizeNullable(request.getContactFacebook()));
        targetValues.put(PortalConstants.KEY_CONTACT_ADDRESS, normalizeNullable(request.getContactAddress()));

        List<ClubSetting> existingEntities = clubSettingRepository.findBySettingKeyIn(PortalConstants.ALL_CLUB_SETTING_KEYS);
        Map<String, ClubSetting> existingMap = existingEntities.stream()
                .filter(entity -> entity != null && entity.getSettingKey() != null)
                .collect(Collectors.toMap(ClubSetting::getSettingKey, Function.identity(), (a, b) -> a));

        List<ClubSetting> toSave = new ArrayList<>();
        for (String key : PortalConstants.ALL_CLUB_SETTING_KEYS) {
            ClubSetting entity = existingMap.get(key);
            String val = targetValues.get(key);
            if (entity == null) {
                entity = ClubSetting.builder()
                        .settingKey(key)
                        .settingValue(val)
                        .build();
            } else {
                entity.setSettingValue(val);
            }
            toSave.add(entity);
        }

        clubSettingRepository.saveAll(toSave);
    }

    private void validateOptionalLength(String value, int maxLength) {
        if (value != null && value.trim().length() > maxLength) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, maxLength);
        }
    }

    private String getSettingValueOrDefault(Map<String, String> settings, String key) {
        String val = settings.get(key);
        return (val != null) ? val : "";
    }

    private String normalizeNullable(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "";
        }
        return value.trim();
    }
}
