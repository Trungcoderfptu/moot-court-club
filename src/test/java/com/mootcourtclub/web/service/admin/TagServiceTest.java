package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.TagAdminResponse;
import com.mootcourtclub.web.dto.admin.TagSaveRequest;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleTagRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.util.AdminConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TagServiceTest {

    @Mock
    private TagRepository tagRepository;

    @Mock
    private ArticleTagRepository articleTagRepository;

    @InjectMocks
    private TagService tagService;

    @Test
    void saveTag_shouldGenerateSlugAndRejectDuplicates() {
        TagSaveRequest req = TagSaveRequest.builder().name("Phiên tòa giả định").build();
        when(tagRepository.existsBySlug("phien-toa-gia-dinh")).thenReturn(false);
        when(tagRepository.save(any(Tag.class))).thenAnswer(inv -> {
            Tag t = inv.getArgument(0);
            t.setId(3);
            return t;
        });

        TagAdminResponse created = tagService.saveTag(req);
        assertEquals(3, created.getId());
        assertEquals("phien-toa-gia-dinh", created.getSlug());

        when(tagRepository.existsBySlug("phien-toa-gia-dinh")).thenReturn(true);
        AppException ex = assertThrows(AppException.class, () -> tagService.saveTag(req));
        assertEquals(AdminConstants.E_TAG_SLUG_EXISTS, ex.getErrorCode());
    }

    @Test
    void deleteTag_shouldDetachArticleTagsThenDeleteTag() {
        Tag tag = Tag.builder().id(4).name("Hội thảo").slug("hoi-thao").build();
        when(tagRepository.findById(4)).thenReturn(Optional.of(tag));

        tagService.deleteTag(4);

        InOrder order = inOrder(articleTagRepository, tagRepository);
        order.verify(articleTagRepository).deleteByIdTagId(4);
        order.verify(tagRepository).delete(tag);
    }
}
