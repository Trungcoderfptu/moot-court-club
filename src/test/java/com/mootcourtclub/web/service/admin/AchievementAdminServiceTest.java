package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.AchievementAdminResponse;
import com.mootcourtclub.web.dto.admin.AchievementSaveRequest;
import com.mootcourtclub.web.entity.Achievement;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AchievementRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AchievementAdminServiceTest {

    @Mock
    private AchievementRepository achievementRepository;

    @InjectMocks
    private AchievementAdminService achievementAdminService;

    @Test
    void getAllAchievements_shouldReturnMappedListOrdered() {
        Achievement a1 = Achievement.builder()
                .id(1)
                .title("Giải Nhất Quốc Gia")
                .achievedYear("2026")
                .description("Mô tả giải thưởng")
                .imageUrl("/images/placeholders/achievement-1.svg")
                .displayOrder(1)
                .build();
        when(achievementRepository.findAllByOrderByAchievedYearDescDisplayOrderAscIdDesc())
                .thenReturn(List.of(a1));

        List<AchievementAdminResponse> result = achievementAdminService.getAllAchievements();

        assertEquals(1, result.size());
        assertEquals("Giải Nhất Quốc Gia", result.get(0).getTitle());
        assertEquals("2026", result.get(0).getAchievedYear());
    }

    @Test
    void getAchievementFormById_whenFound_shouldReturnForm() {
        Achievement achievement = Achievement.builder()
                .id(2)
                .title("Câu lạc bộ Xuất sắc")
                .achievedYear("2025")
                .description("Chi tiết")
                .imageUrl("/uploads/achievements/ach-2.png")
                .displayOrder(2)
                .build();
        when(achievementRepository.findById(2)).thenReturn(Optional.of(achievement));

        AchievementSaveRequest form = achievementAdminService.getAchievementFormById(2);

        assertNotNull(form);
        assertEquals(2, form.getId());
        assertEquals("Câu lạc bộ Xuất sắc", form.getTitle());
        assertEquals("2025", form.getAchievedYear());
    }

    @Test
    void getAchievementFormById_whenNotFound_shouldThrowAppException() {
        when(achievementRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> achievementAdminService.getAchievementFormById(99));
        assertEquals(AdminConstants.E_ACHIEVEMENT_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void saveAchievement_whenCreateValid_shouldSaveAndReturn() {
        AchievementSaveRequest request = AchievementSaveRequest.builder()
                .title("Quán quân Moot Court")
                .achievedYear("2026")
                .description("Vô địch phiên tòa")
                .imageUrl("/uploads/achievements/new.webp")
                .displayOrder(3)
                .build();

        when(achievementRepository.save(any(Achievement.class))).thenAnswer(inv -> {
            Achievement a = inv.getArgument(0);
            a.setId(10);
            return a;
        });

        AchievementAdminResponse response = achievementAdminService.saveAchievement(request);

        assertEquals(10, response.getId());
        assertEquals("Quán quân Moot Court", response.getTitle());
        assertEquals("2026", response.getAchievedYear());
        assertEquals("/uploads/achievements/new.webp", response.getImageUrl());
    }

    @Test
    void saveAchievement_whenUpdateValid_shouldUpdateAndReturn() {
        Achievement existing = Achievement.builder()
                .id(1)
                .title("Giải Ba")
                .achievedYear("2024")
                .displayOrder(1)
                .build();
        when(achievementRepository.findById(1)).thenReturn(Optional.of(existing));
        when(achievementRepository.save(any(Achievement.class))).thenAnswer(inv -> inv.getArgument(0));

        AchievementSaveRequest request = AchievementSaveRequest.builder()
                .id(1)
                .title("Giải Nhì")
                .achievedYear("2025")
                .description("Cập nhật thành tích")
                .imageUrl("https://example.com/ach.jpg")
                .displayOrder(5)
                .build();

        AchievementAdminResponse response = achievementAdminService.saveAchievement(request);

        assertEquals("Giải Nhì", response.getTitle());
        assertEquals("2025", response.getAchievedYear());
        assertEquals("https://example.com/ach.jpg", response.getImageUrl());
        assertEquals(5, response.getDisplayOrder());
    }

    @Test
    void saveAchievement_whenInvalidUrl_shouldThrowAppException() {
        AchievementSaveRequest unsafeImgReq = AchievementSaveRequest.builder()
                .title("Giải thưởng")
                .achievedYear("2026")
                .imageUrl("javascript:alert(1)")
                .displayOrder(0)
                .build();

        AppException ex = assertThrows(AppException.class, () -> achievementAdminService.saveAchievement(unsafeImgReq));
        assertEquals(CommonConstants.E_INVALID_URL, ex.getErrorCode());
    }

    @Test
    void saveAchievement_whenBlankRequiredFields_shouldThrowAppException() {
        AchievementSaveRequest blankTitle = AchievementSaveRequest.builder()
                .title("   ")
                .achievedYear("2026")
                .build();
        AppException exTitle = assertThrows(AppException.class, () -> achievementAdminService.saveAchievement(blankTitle));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exTitle.getErrorCode());

        AchievementSaveRequest blankYear = AchievementSaveRequest.builder()
                .title("Giải")
                .achievedYear("   ")
                .build();
        AppException exYear = assertThrows(AppException.class, () -> achievementAdminService.saveAchievement(blankYear));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exYear.getErrorCode());
    }

    @Test
    void deleteAchievement_shouldDeleteOnlyRecordFromRepository() {
        Achievement achievement = Achievement.builder()
                .id(7)
                .title("Giải thưởng 7")
                .achievedYear("2025")
                .imageUrl("/uploads/achievements/ach-7.png")
                .build();
        when(achievementRepository.findById(7)).thenReturn(Optional.of(achievement));

        achievementAdminService.deleteAchievement(7);

        verify(achievementRepository).delete(achievement);
    }

    @Test
    void deleteAchievement_whenNotFound_shouldThrowAppException() {
        when(achievementRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> achievementAdminService.deleteAchievement(99));
        assertEquals(AdminConstants.E_ACHIEVEMENT_NOT_FOUND, ex.getErrorCode());
    }
}
