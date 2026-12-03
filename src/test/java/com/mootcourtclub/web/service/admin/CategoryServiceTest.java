package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.CategoryAdminResponse;
import com.mootcourtclub.web.dto.admin.CategorySaveRequest;
import com.mootcourtclub.web.entity.Category;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleRepository;
import com.mootcourtclub.web.repository.CategoryRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private org.springframework.context.ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void saveCategory_shouldAutoGenerateSlugOnCreateAndUpdate() {
        CategorySaveRequest createReq = CategorySaveRequest.builder()
                .name("Phân tích Án lệ")
                .slug("  ")
                .description("Mô tả")
                .displayOrder(1)
                .build();

        when(categoryRepository.existsBySlug("phan-tich-an-le")).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            c.setId(10);
            return c;
        });

        CategoryAdminResponse created = categoryService.saveCategory(createReq);

        assertEquals(10, created.getId());
        assertEquals("phan-tich-an-le", created.getSlug());

        Category existing = Category.builder()
                .id(10)
                .name("Phân tích Án lệ")
                .slug("phan-tich-an-le")
                .displayOrder(1)
                .build();
        CategorySaveRequest updateReq = CategorySaveRequest.builder()
                .id(10)
                .name("Án lệ Dân sự")
                .slug("phan-tich-an-le")
                .displayOrder(2)
                .build();
        when(categoryRepository.findById(10)).thenReturn(Optional.of(existing));
        when(categoryRepository.existsBySlugAndIdNot("phan-tich-an-le", 10)).thenReturn(false);

        CategoryAdminResponse updated = categoryService.saveCategory(updateReq);
        assertEquals("phan-tich-an-le", updated.getSlug());
        assertEquals(2, updated.getDisplayOrder());
    }

    @Test
    void saveCategory_shouldThrowWhenSlugDuplicateOrEmptyAfterNormalize() {
        CategorySaveRequest dupReq = CategorySaveRequest.builder()
                .name("Kỹ năng Tranh tụng")
                .displayOrder(1)
                .build();
        when(categoryRepository.existsBySlug("ky-nang-tranh-tung")).thenReturn(true);

        AppException dupEx = assertThrows(AppException.class, () -> categoryService.saveCategory(dupReq));
        assertEquals(AdminConstants.E_CATEGORY_SLUG_EXISTS, dupEx.getErrorCode());

        CategorySaveRequest symbolOnlyReq = CategorySaveRequest.builder()
                .name("@@@###")
                .displayOrder(0)
                .build();
        AppException emptySlugEx = assertThrows(AppException.class, () -> categoryService.saveCategory(symbolOnlyReq));
        assertEquals(CommonConstants.E_VALIDATION_FAILED, emptySlugEx.getErrorCode());
    }

    @Test
    void deleteCategory_shouldBlockWhenHasArticlesBr02AndDeleteWhenEmpty() {
        Category catWithArticles = Category.builder().id(1).name("Tin tức").slug("tin-tuc").build();
        when(categoryRepository.findById(1)).thenReturn(Optional.of(catWithArticles));
        when(articleRepository.existsByCategoryId(1)).thenReturn(true);

        AppException ex = assertThrows(AppException.class, () -> categoryService.deleteCategory(1));
        assertEquals(AdminConstants.E_CATEGORY_HAS_ARTICLES, ex.getErrorCode());
        verify(categoryRepository, never()).delete(any());

        Category emptyCat = Category.builder().id(2).name("Rỗng").slug("rong").build();
        when(categoryRepository.findById(2)).thenReturn(Optional.of(emptyCat));
        when(articleRepository.existsByCategoryId(2)).thenReturn(false);

        categoryService.deleteCategory(2);
        verify(categoryRepository).delete(emptyCat);
    }
}
