package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.BannerAdminResponse;
import com.mootcourtclub.web.dto.admin.BannerSaveRequest;
import com.mootcourtclub.web.entity.Banner;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.BannerRepository;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BannerAdminServiceTest {

    @Mock
    private BannerRepository bannerRepository;

    @InjectMocks
    private BannerAdminService bannerAdminService;

    @Test
    void getAllBanners_shouldReturnMappedList() {
        Banner b1 = Banner.builder()
                .id(1)
                .title("Banner 1")
                .subtitle("Subtitle 1")
                .imageUrl("/images/placeholders/banner-1.svg")
                .targetUrl("/ve-chung-toi")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(bannerRepository.findAllByOrderByDisplayOrderAscIdAsc()).thenReturn(List.of(b1));

        List<BannerAdminResponse> result = bannerAdminService.getAllBanners();

        assertEquals(1, result.size());
        assertEquals("Banner 1", result.get(0).getTitle());
        assertEquals("/images/placeholders/banner-1.svg", result.get(0).getImageUrl());
    }

    @Test
    void getBannerFormById_whenFound_shouldReturnForm() {
        Banner banner = Banner.builder()
                .id(2)
                .title("Banner 2")
                .subtitle("Subtitle 2")
                .imageUrl("/images/placeholders/banner-2.svg")
                .targetUrl("/tin-tuc")
                .displayOrder(2)
                .isActive(false)
                .build();
        when(bannerRepository.findById(2)).thenReturn(Optional.of(banner));

        BannerSaveRequest form = bannerAdminService.getBannerFormById(2);

        assertNotNull(form);
        assertEquals(2, form.getId());
        assertEquals("Banner 2", form.getTitle());
        assertFalse(form.getIsActive());
    }

    @Test
    void getBannerFormById_whenNotFound_shouldThrowAppException() {
        when(bannerRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> bannerAdminService.getBannerFormById(99));
        assertEquals(AdminConstants.E_BANNER_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void saveBanner_whenCreateValid_shouldSaveAndReturn() {
        BannerSaveRequest request = BannerSaveRequest.builder()
                .title("Banner Mới")
                .subtitle("Mô tả banner mới")
                .imageUrl("/uploads/banners/new.webp")
                .targetUrl("/tin-tuc/moi")
                .displayOrder(3)
                .isActive(true)
                .build();

        when(bannerRepository.save(any(Banner.class))).thenAnswer(inv -> {
            Banner b = inv.getArgument(0);
            b.setId(10);
            return b;
        });

        BannerAdminResponse response = bannerAdminService.saveBanner(request);

        assertEquals(10, response.getId());
        assertEquals("Banner Mới", response.getTitle());
        assertEquals("/uploads/banners/new.webp", response.getImageUrl());
        assertTrue(response.getIsActive());
    }

    @Test
    void saveBanner_whenUpdateValid_shouldUpdateAndReturn() {
        Banner existing = Banner.builder()
                .id(1)
                .title("Cũ")
                .imageUrl("/uploads/old.png")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(bannerRepository.findById(1)).thenReturn(Optional.of(existing));
        when(bannerRepository.save(any(Banner.class))).thenAnswer(inv -> inv.getArgument(0));

        BannerSaveRequest request = BannerSaveRequest.builder()
                .id(1)
                .title("Đã đổi tên")
                .subtitle("Đổi mô tả")
                .imageUrl("https://example.com/banner.jpg")
                .targetUrl(null)
                .displayOrder(5)
                .isActive(false)
                .build();

        BannerAdminResponse response = bannerAdminService.saveBanner(request);

        assertEquals("Đã đổi tên", response.getTitle());
        assertEquals("https://example.com/banner.jpg", response.getImageUrl());
        assertEquals(5, response.getDisplayOrder());
        assertFalse(response.getIsActive());
    }

    @Test
    void saveBanner_whenInvalidUrl_shouldThrowAppException() {
        BannerSaveRequest unsafeImageReq = BannerSaveRequest.builder()
                .title("Banner")
                .imageUrl("javascript:alert(1)")
                .displayOrder(0)
                .build();

        AppException exImg = assertThrows(AppException.class, () -> bannerAdminService.saveBanner(unsafeImageReq));
        assertEquals(CommonConstants.E_INVALID_URL, exImg.getErrorCode());

        BannerSaveRequest unsafeTargetReq = BannerSaveRequest.builder()
                .title("Banner")
                .imageUrl("/uploads/banner.png")
                .targetUrl("data:text/html,<script>")
                .displayOrder(0)
                .build();

        AppException exTarget = assertThrows(AppException.class, () -> bannerAdminService.saveBanner(unsafeTargetReq));
        assertEquals(CommonConstants.E_INVALID_URL, exTarget.getErrorCode());
    }

    @Test
    void saveBanner_whenBlankTitleOrImage_shouldThrowAppException() {
        BannerSaveRequest blankTitle = BannerSaveRequest.builder()
                .title("   ")
                .imageUrl("/uploads/test.png")
                .build();
        AppException exTitle = assertThrows(AppException.class, () -> bannerAdminService.saveBanner(blankTitle));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exTitle.getErrorCode());

        BannerSaveRequest blankImage = BannerSaveRequest.builder()
                .title("Tiêu đề")
                .imageUrl("   ")
                .build();
        AppException exImage = assertThrows(AppException.class, () -> bannerAdminService.saveBanner(blankImage));
        assertEquals(CommonConstants.E_REQUIRED_FIELD, exImage.getErrorCode());
    }

    @Test
    void toggleBannerStatus_shouldToggleIsActive() {
        Banner activeBanner = Banner.builder()
                .id(5)
                .title("Banner 5")
                .imageUrl("/images/placeholders/banner-1.svg")
                .isActive(true)
                .build();
        when(bannerRepository.findById(5)).thenReturn(Optional.of(activeBanner));

        bannerAdminService.toggleBannerStatus(5);

        assertFalse(activeBanner.getIsActive());
        verify(bannerRepository).save(activeBanner);
    }

    @Test
    void deleteBanner_shouldDeleteOnlyRecordFromRepository() {
        Banner banner = Banner.builder()
                .id(7)
                .title("Banner 7")
                .imageUrl("/uploads/banners/banner-7.png")
                .build();
        when(bannerRepository.findById(7)).thenReturn(Optional.of(banner));

        bannerAdminService.deleteBanner(7);

        verify(bannerRepository).delete(banner);
    }

    @Test
    void deleteBanner_whenNotFound_shouldThrowAppException() {
        when(bannerRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> bannerAdminService.deleteBanner(99));
        assertEquals(AdminConstants.E_BANNER_NOT_FOUND, ex.getErrorCode());
    }
}
