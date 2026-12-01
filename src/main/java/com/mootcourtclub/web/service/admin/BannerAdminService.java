package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.BannerAdminResponse;
import com.mootcourtclub.web.dto.admin.BannerSaveRequest;
import com.mootcourtclub.web.entity.Banner;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.BannerRepository;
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
public class BannerAdminService {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_SUBTITLE_LENGTH = 500;
    private static final int MAX_URL_LENGTH = 500;

    private final BannerRepository bannerRepository;

    @Transactional(readOnly = true)
    public List<BannerAdminResponse> getAllBanners() {
        return bannerRepository.findAllByOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BannerSaveRequest getBannerFormById(Integer id) {
        Banner banner = findBannerOrThrow(id);
        return BannerSaveRequest.builder()
                .id(banner.getId())
                .title(banner.getTitle())
                .subtitle(banner.getSubtitle())
                .imageUrl(banner.getImageUrl())
                .targetUrl(banner.getTargetUrl())
                .displayOrder(banner.getDisplayOrder())
                .isActive(banner.getIsActive())
                .build();
    }

    @Transactional
    public BannerAdminResponse saveBanner(BannerSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }

        Validator.validateLength(request.getTitle(), 1, MAX_TITLE_LENGTH, CommonConstants.E_INVALID_LENGTH);

        if (request.getSubtitle() != null && request.getSubtitle().trim().length() > MAX_SUBTITLE_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_SUBTITLE_LENGTH);
        }

        Validator.requireNonBlank(request.getImageUrl(), CommonConstants.E_REQUIRED_FIELD);
        if (request.getImageUrl().trim().length() > MAX_URL_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 1, MAX_URL_LENGTH);
        }
        Validator.validateSafeUrl(request.getImageUrl(), CommonConstants.E_INVALID_URL);

        if (request.getTargetUrl() != null && !request.getTargetUrl().trim().isEmpty()) {
            if (request.getTargetUrl().trim().length() > MAX_URL_LENGTH) {
                throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_URL_LENGTH);
            }
            Validator.validateSafeUrl(request.getTargetUrl(), CommonConstants.E_INVALID_URL);
        }

        Banner banner;
        if (request.getId() == null) {
            banner = new Banner();
        } else {
            banner = findBannerOrThrow(request.getId());
        }

        banner.setTitle(request.getTitle().trim());
        banner.setSubtitle(normalizeNullableText(request.getSubtitle()));
        banner.setImageUrl(request.getImageUrl().trim());
        banner.setTargetUrl(normalizeNullableText(request.getTargetUrl()));
        banner.setDisplayOrder(request.getDisplayOrder() != null ? Math.max(0, request.getDisplayOrder()) : 0);
        banner.setIsActive(request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE);

        Banner saved = bannerRepository.save(banner);
        return toResponse(saved);
    }

    @Transactional
    public void toggleBannerStatus(Integer id) {
        Banner banner = findBannerOrThrow(id);
        banner.setIsActive(!Boolean.TRUE.equals(banner.getIsActive()));
        bannerRepository.save(banner);
    }

    @Transactional
    public void deleteBanner(Integer id) {
        Banner banner = findBannerOrThrow(id);
        bannerRepository.delete(banner);
    }

    private Banner findBannerOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_BANNER_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return bannerRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_BANNER_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private String normalizeNullableText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private BannerAdminResponse toResponse(Banner banner) {
        return BannerAdminResponse.builder()
                .id(banner.getId())
                .title(banner.getTitle())
                .subtitle(banner.getSubtitle())
                .imageUrl(banner.getImageUrl())
                .targetUrl(banner.getTargetUrl())
                .displayOrder(banner.getDisplayOrder())
                .isActive(banner.getIsActive())
                .build();
    }
}
