package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.CategoryAdminResponse;
import com.mootcourtclub.web.dto.admin.CategorySaveRequest;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.service.MenuChangedEvent;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.SlugUtil;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_SLUG_LENGTH = 120;
    private static final int MAX_DESCRIPTION_LENGTH = 500;

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional(readOnly = true)
    public List<CategoryAdminResponse> getAllCategories() {
        return categoryRepository.findAllByOrderByDisplayOrderAscNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategorySaveRequest getCategoryFormById(Integer id) {
        Category category = findCategoryOrThrow(id);
        return CategorySaveRequest.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .displayOrder(category.getDisplayOrder())
                .build();
    }

    @Transactional
    public CategoryAdminResponse saveCategory(CategorySaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        Validator.validateLength(request.getName(), 1, MAX_NAME_LENGTH, CommonConstants.E_INVALID_LENGTH);
        if (request.getDescription() != null && request.getDescription().trim().length() > MAX_DESCRIPTION_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_DESCRIPTION_LENGTH);
        }

        String resolvedSlug = SlugUtil.resolveSlug(request.getSlug(), request.getName());
        Validator.validateLength(resolvedSlug, 1, MAX_SLUG_LENGTH, CommonConstants.E_INVALID_LENGTH);

        Category category;
        if (request.getId() == null) {
            if (categoryRepository.existsBySlug(resolvedSlug)) {
                throw new AppException(AdminConstants.E_CATEGORY_SLUG_EXISTS, HttpStatus.CONFLICT);
            }
            category = new Category();
        } else {
            category = findCategoryOrThrow(request.getId());
            if (categoryRepository.existsBySlugAndIdNot(resolvedSlug, category.getId())) {
                throw new AppException(AdminConstants.E_CATEGORY_SLUG_EXISTS, HttpStatus.CONFLICT);
            }
        }

        category.setName(request.getName().trim());
        category.setSlug(resolvedSlug);
        category.setDescription(normalizeNullableText(request.getDescription()));
        category.setDisplayOrder(request.getDisplayOrder() != null ? Math.max(0, request.getDisplayOrder()) : 0);

        Category saved = categoryRepository.save(category);
        eventPublisher.publishEvent(new MenuChangedEvent());
        return toResponse(saved);
    }

    @Transactional
    public void deleteCategory(Integer id) {
        Category category = findCategoryOrThrow(id);
        // BR-02: Cam xoa danh muc dang chua bai viet
        if (articleRepository.existsByCategoryId(category.getId())) {
            throw new AppException(AdminConstants.E_CATEGORY_HAS_ARTICLES, HttpStatus.CONFLICT);
        }
        categoryRepository.delete(category);
        eventPublisher.publishEvent(new MenuChangedEvent());
    }

    private Category findCategoryOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return categoryRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_CATEGORY_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private String normalizeNullableText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private CategoryAdminResponse toResponse(Category category) {
        return CategoryAdminResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .description(category.getDescription())
                .displayOrder(category.getDisplayOrder())
                .build();
    }
}
