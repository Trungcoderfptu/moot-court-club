package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ExecutiveMemberAdminResponse;
import com.mootcourtclub.web.dto.admin.ExecutiveMemberSaveRequest;
import com.mootcourtclub.web.entity.ExecutiveMember;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ExecutiveMemberRepository;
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
public class ExecutiveMemberAdminService {

    private static final int MAX_FULL_NAME_LENGTH = 100;
    private static final int MAX_ROLE_TITLE_LENGTH = 100;
    private static final int MAX_TERM_LENGTH = 50;
    private static final int MAX_URL_LENGTH = 500;

    private final ExecutiveMemberRepository executiveMemberRepository;

    @Transactional(readOnly = true)
    public List<ExecutiveMemberAdminResponse> getAllMembers() {
        return executiveMemberRepository.findAllByOrderByDisplayOrderAscIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ExecutiveMemberSaveRequest getMemberFormById(Integer id) {
        ExecutiveMember member = findMemberOrThrow(id);
        return ExecutiveMemberSaveRequest.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .roleTitle(member.getRoleTitle())
                .term(member.getTerm())
                .avatarUrl(member.getAvatarUrl())
                .bio(member.getBio())
                .displayOrder(member.getDisplayOrder())
                .isActive(member.getIsActive())
                .build();
    }

    @Transactional
    public ExecutiveMemberAdminResponse saveMember(ExecutiveMemberSaveRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }

        Validator.validateLength(request.getFullName(), 1, MAX_FULL_NAME_LENGTH, CommonConstants.E_INVALID_LENGTH);
        Validator.validateLength(request.getRoleTitle(), 1, MAX_ROLE_TITLE_LENGTH, CommonConstants.E_INVALID_LENGTH);
        if (request.getTerm() != null && request.getTerm().trim().length() > MAX_TERM_LENGTH) {
            throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_TERM_LENGTH);
        }

        if (request.getAvatarUrl() != null && !request.getAvatarUrl().trim().isEmpty()) {
            if (request.getAvatarUrl().trim().length() > MAX_URL_LENGTH) {
                throw new AppException(CommonConstants.E_INVALID_LENGTH, HttpStatus.BAD_REQUEST, 0, MAX_URL_LENGTH);
            }
            Validator.validateSafeUrl(request.getAvatarUrl(), CommonConstants.E_INVALID_URL);
        }

        ExecutiveMember member;
        if (request.getId() == null) {
            member = new ExecutiveMember();
        } else {
            member = findMemberOrThrow(request.getId());
        }

        member.setFullName(request.getFullName().trim());
        member.setRoleTitle(request.getRoleTitle().trim());
        // cột term bắt buộc có giá trị nên chưa biết nhiệm kỳ thì lưu chuỗi rỗng
        member.setTerm(request.getTerm() == null ? "" : request.getTerm().trim());
        member.setAvatarUrl(normalizeNullableText(request.getAvatarUrl()));
        member.setBio(normalizeNullableText(request.getBio()));
        member.setDisplayOrder(request.getDisplayOrder() != null ? Math.max(0, request.getDisplayOrder()) : 0);
        member.setIsActive(request.getIsActive() != null ? request.getIsActive() : Boolean.TRUE);

        ExecutiveMember saved = executiveMemberRepository.save(member);
        return toResponse(saved);
    }

    @Transactional
    public void toggleMemberStatus(Integer id) {
        ExecutiveMember member = findMemberOrThrow(id);
        member.setIsActive(!Boolean.TRUE.equals(member.getIsActive()));
        executiveMemberRepository.save(member);
    }

    @Transactional
    public void deleteMember(Integer id) {
        ExecutiveMember member = findMemberOrThrow(id);
        executiveMemberRepository.delete(member);
    }

    private ExecutiveMember findMemberOrThrow(Integer id) {
        if (id == null) {
            throw new AppException(AdminConstants.E_MEMBER_NOT_FOUND, HttpStatus.NOT_FOUND);
        }
        return executiveMemberRepository.findById(id)
                .orElseThrow(() -> new AppException(AdminConstants.E_MEMBER_NOT_FOUND, HttpStatus.NOT_FOUND));
    }

    private String normalizeNullableText(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }

    private ExecutiveMemberAdminResponse toResponse(ExecutiveMember member) {
        return ExecutiveMemberAdminResponse.builder()
                .id(member.getId())
                .fullName(member.getFullName())
                .roleTitle(member.getRoleTitle())
                .term(member.getTerm())
                .avatarUrl(member.getAvatarUrl())
                .bio(member.getBio())
                .displayOrder(member.getDisplayOrder())
                .isActive(member.getIsActive())
                .build();
    }
}
