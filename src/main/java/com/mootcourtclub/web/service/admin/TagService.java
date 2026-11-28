package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.TagAdminResponse;
import com.mootcourtclub.web.dto.admin.TagSaveRequest;
import com.mootcourtclub.web.entity.Tag;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ArticleTagRepository;
import com.mootcourtclub.web.repository.TagRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.SlugUtil;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TagService {

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_SLUG_LENGTH = 120;

    private final TagRepository tagRepository;
    private final ArticleTagRepository articleTagRepository;

    @Transactional(readOnly = true)
    public List<TagAdminResponse> getAllTags() {
        return tagRepository.findAllByOrderByNameAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TagSaveRequest getTagFormById(Integer id) {
        Tag tag = findTagOrThrow(id);
        return TagSaveRequest.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }

    @Transactional
    public TagAdminResponse saveTag(TagSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        Validator.validateLength(request.getName(), 1, MAX_NAME_LENGTH, CommonConstants.E_INVALID_LENGTH);

        String resolvedSlug = SlugUtil.resolveSlug(request.getSlug(), request.getName());
        Validator.validateLength(resolvedSlug, 1, MAX_SLUG_LENGTH, CommonConstants.E_INVALID_LENGTH);

        Tag tag;
        if (request.getId() == null) {
            if (tagRepository.existsBySlug(resolvedSlug)) {
                throw new AppException(AdminConstants.E_TAG_SLUG_EXISTS, HttpStatus.CONFLICT);
            }
            tag = new Tag();
        } else {
            tag = findTagOrThrow(request.getId());
            if (tagRepository.existsBySlugAndIdNot(resolvedSlug, tag.getId())) {
                throw new AppException(AdminConstants.E_TAG_SLUG_EXISTS, HttpStatus.CONFLICT);
            }
        }

        tag.setName(request.getName().trim());
        tag.setSlug(resolvedSlug);

        Tag saved = tagRepository.save(tag);
        return toResponse(saved);
    }

    @Transactional
    public void deleteTag(Integer id) {
        Tag tag = findTagOrThrow(id);
        articleTagRepository.deleteByIdTagId(tag.getId());
        tagRepository.delete(tag);
    }

    private Tag findTagOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_TAG_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return tagRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_TAG_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private TagAdminResponse toResponse(Tag tag) {
        return TagAdminResponse.builder()
                .id(tag.getId())
                .name(tag.getName())
                .slug(tag.getSlug())
                .build();
    }
}
