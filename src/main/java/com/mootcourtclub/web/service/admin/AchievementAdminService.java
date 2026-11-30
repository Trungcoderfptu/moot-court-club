package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AchievementAdminResponse;
import com.mootcourtclub.web.dto.admin.AchievementSaveRequest;
import com.mootcourtclub.web.entity.Achievement;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AchievementRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AchievementAdminService {

    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_YEAR_LENGTH = 50;
    private static final int MAX_URL_LENGTH = 500;

    private final AchievementRepository achievementRepository;

    @Transactional(readOnly = true)
    public List<AchievementAdminResponse> getAllAchievements() {
        return achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AchievementSaveRequest getAchievementFormById(Integer id) {
        Achievement achievement = findAchievementOrThrow(id);
        return AchievementSaveRequest.builder()
                .id(achievement.getId())
                .title(achievement.getTitle())
                .achievedYear(achievement.getAchievedYear())
                .description(achievement.getDescription())
                .imageUrl(achievement.getImageUrl())
                .displayOrder(achievement.getDisplayOrder())
                .build();
    }

    @Transactional
    public AchievementAdminResponse saveAchievement(AchievementSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }

        Validator.validateLength(request.getTitle(), 1, MAX_TITLE_LENGTH, CommonConstants.E_INVALID_LENGTH);
        Validator.validateLength(request.getAchievedYear(), 1, MAX_YEAR_LENGTH, CommonConstants.E_INVALID_LENGTH);

        if (request.getImageUrl() != null && !request.getImageUrl().trim().isEmpty()) {
            if (request.getImageUrl().trim().length() > MAX_URL_LENGTH) {
                throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_URL_LENGTH);
            }
            Validator.validateSafeUrl(request.getImageUrl(), CommonConstants.E_INVALID_URL);
        }

        Achievement achievement;
        if (request.getId() == null) {
            achievement = new Achievement();
        } else {
            achievement = findAchievementOrThrow(request.getId());
        }

        achievement.setTitle(request.getTitle().trim());
        achievement.setAchievedYear(request.getAchievedYear().trim());
        achievement.setDescription(normalizeNullableText(request.getDescription()));
        achievement.setImageUrl(normalizeNullableText(request.getImageUrl()));
        achievement.setDisplayOrder(request.getDisplayOrder() != null ? Math.max(0, request.getDisplayOrder()) : 0);

        Achievement saved = achievementRepository.save(achievement);
        return toResponse(saved);
    }

    @Transactional
    public void deleteAchievement(Integer id) {
        Achievement achievement = findAchievementOrThrow(id);
        achievementRepository.delete(achievement);
    }

    private Achievement findAchievementOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_ACHIEVEMENT_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return achievementRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_ACHIEVEMENT_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private String normalizeNullableText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private AchievementAdminResponse toResponse(Achievement achievement) {
        return AchievementAdminResponse.builder()
                .id(achievement.getId())
                .title(achievement.getTitle())
                .achievedYear(achievement.getAchievedYear())
                .description(achievement.getDescription())
                .imageUrl(achievement.getImageUrl())
                .displayOrder(achievement.getDisplayOrder())
                .build();
    }
}
