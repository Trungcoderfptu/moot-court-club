package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ExecutiveMemberAdminResponse;
import com.mootcourtclub.web.dto.admin.ExecutiveMemberSaveRequest;
import com.mootcourtclub.web.entity.ExecutiveMember;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.ExecutiveMemberRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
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
class ExecutiveMemberAdminServiceTest {

    @Mock
    private ExecutiveMemberRepository memberRepository;

    @InjectMocks
    private ExecutiveMemberAdminService memberAdminService;

    @Test
    void getAllMembers_shouldReturnMappedList() {
        ExecutiveMember m1 = ExecutiveMember.builder()
                .id(1)
                .fullName("Lê Hoàng Nam")
                .roleTitle("Chủ nhiệm CLB")
                .term("2025 - 2026")
                .avatarUrl("/images/placeholders/member-1.svg")
                .bio("Tiểu sử")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(memberRepository.findAllByOrderByDisplayOrderAscIdAsc()).thenReturn(List.of(m1));

        List<ExecutiveMemberAdminResponse> result = memberAdminService.getAllMembers();

        assertEquals(1, result.size());
        assertEquals("Lê Hoàng Nam", result.get(0).getFullName());
        assertEquals("Chủ nhiệm CLB", result.get(0).getRoleTitle());
    }

    @Test
    void getMemberFormById_whenFound_shouldReturnForm() {
        ExecutiveMember member = ExecutiveMember.builder()
                .id(2)
                .fullName("Phạm Thu Hà")
                .roleTitle("Phó Chủ nhiệm")
                .term("2025 - 2026")
                .avatarUrl("/uploads/members/ha.png")
                .bio("Mô tả")
                .displayOrder(2)
                .isActive(false)
                .build();
        when(memberRepository.findById(2)).thenReturn(Optional.of(member));

        ExecutiveMemberSaveRequest form = memberAdminService.getMemberFormById(2);

        assertNotNull(form);
        assertEquals(2, form.getId());
        assertEquals("Phạm Thu Hà", form.getFullName());
        assertFalse(form.getIsActive());
    }

    @Test
    void getMemberFormById_whenNotFound_shouldThrowAppException() {
        when(memberRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> memberAdminService.getMemberFormById(99));
        assertEquals(AdminConstants.E_MEMBER_NOT_FOUND, ex.getErrorCode());
    }

    @Test
    void saveMember_whenCreateValid_shouldSaveAndReturn() {
        ExecutiveMemberSaveRequest request = ExecutiveMemberSaveRequest.builder()
                .fullName("Đặng Quang Huy")
                .roleTitle("Trưởng ban Truyền thông")
                .term("2025 - 2026")
                .avatarUrl("/uploads/members/huy.webp")
                .bio("Quản lý truyền thông")
                .displayOrder(3)
                .isActive(true)
                .build();

        when(memberRepository.save(any(ExecutiveMember.class))).thenAnswer(inv -> {
            ExecutiveMember m = inv.getArgument(0);
            m.setId(10);
            return m;
        });

        ExecutiveMemberAdminResponse response = memberAdminService.saveMember(request);

        assertEquals(10, response.getId());
        assertEquals("Đặng Quang Huy", response.getFullName());
        assertEquals("/uploads/members/huy.webp", response.getAvatarUrl());
        assertTrue(response.getIsActive());
    }

    @Test
    void saveMember_whenUpdateValid_shouldUpdateAndReturn() {
        ExecutiveMember existing = ExecutiveMember.builder()
                .id(1)
                .fullName("Tên cũ")
                .roleTitle("Chức cũ")
                .term("2024 - 2025")
                .displayOrder(1)
                .isActive(true)
                .build();
        when(memberRepository.findById(1)).thenReturn(Optional.of(existing));
        when(memberRepository.save(any(ExecutiveMember.class))).thenAnswer(inv -> inv.getArgument(0));

        ExecutiveMemberSaveRequest request = ExecutiveMemberSaveRequest.builder()
                .id(1)
                .fullName("Tên mới")
                .roleTitle("Chức mới")
                .term("2025 - 2026")
                .avatarUrl("https://example.com/avatar.jpg")
                .bio("Bio mới")
                .displayOrder(5)
                .isActive(false)
                .build();

        ExecutiveMemberAdminResponse response = memberAdminService.saveMember(request);

        assertEquals("Tên mới", response.getFullName());
        assertEquals("https://example.com/avatar.jpg", response.getAvatarUrl());
        assertEquals(5, response.getDisplayOrder());
        assertFalse(response.getIsActive());
    }

    @Test
    void saveMember_whenInvalidUrl_shouldThrowAppException() {
        ExecutiveMemberSaveRequest unsafeAvatarReq = ExecutiveMemberSaveRequest.builder()
                .fullName("Thành viên")
                .roleTitle("Chức danh")
                .term("2025 - 2026")
                .avatarUrl("javascript:alert(1)")
                .displayOrder(0)
                .build();

        AppException ex = assertThrows(AppException.class, () -> memberAdminService.saveMember(unsafeAvatarReq));
        assertEquals(CommonConstants.E_INVALID_URL, ex.getErrorCode());
    }

    @Test
    void saveMember_whenBlankRequiredFields_shouldThrowAppException() {
        ExecutiveMemberSaveRequest blankName = ExecutiveMemberSaveRequest.builder()
                .fullName("   ")
                .roleTitle("Chức vụ")
                .term("2025")
                .build();
        AppException exName = assertThrows(AppException.class, () -> memberAdminService.saveMember(blankName));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exName.getErrorCode());

        ExecutiveMemberSaveRequest blankRole = ExecutiveMemberSaveRequest.builder()
                .fullName("Tên")
                .roleTitle("   ")
                .term("2025")
                .build();
        AppException exRole = assertThrows(AppException.class, () -> memberAdminService.saveMember(blankRole));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exRole.getErrorCode());

        ExecutiveMemberSaveRequest longTerm = ExecutiveMemberSaveRequest.builder()
                .fullName("Tên")
                .roleTitle("Chức vụ")
                .term("A".repeat(51))
                .build();
        AppException exTerm = assertThrows(AppException.class, () -> memberAdminService.saveMember(longTerm));
        assertEquals(CommonConstants.E_INVALID_LENGTH, exTerm.getErrorCode());
    }

    @Test
    void saveMember_whenTermBlank_shouldSaveEmptyTerm() {
        when(memberRepository.save(any(ExecutiveMember.class))).thenAnswer(call -> call.getArgument(0));

        memberAdminService.saveMember(ExecutiveMemberSaveRequest.builder()
                .fullName("Tên")
                .roleTitle("Chức vụ")
                .term("   ")
                .build());

        ArgumentCaptor<ExecutiveMember> captor = ArgumentCaptor.forClass(ExecutiveMember.class);
        verify(memberRepository).save(captor.capture());
        assertEquals("", captor.getValue().getTerm());
    }

    @Test
    void toggleMemberStatus_shouldToggleIsActive() {
        ExecutiveMember activeMember = ExecutiveMember.builder()
                .id(5)
                .fullName("Thành viên 5")
                .roleTitle("Vai trò")
                .term("2025")
                .isActive(true)
                .build();
        when(memberRepository.findById(5)).thenReturn(Optional.of(activeMember));

        memberAdminService.toggleMemberStatus(5);

        assertFalse(activeMember.getIsActive());
        verify(memberRepository).save(activeMember);
    }

    @Test
    void deleteMember_shouldDeleteOnlyRecordFromRepository() {
        ExecutiveMember member = ExecutiveMember.builder()
                .id(7)
                .fullName("Thành viên 7")
                .roleTitle("Vai trò")
                .term("2025")
                .avatarUrl("/uploads/members/member-7.png")
                .build();
        when(memberRepository.findById(7)).thenReturn(Optional.of(member));

        memberAdminService.deleteMember(7);

        verify(memberRepository).delete(member);
    }

    @Test
    void deleteMember_whenNotFound_shouldThrowAppException() {
        when(memberRepository.findById(99)).thenReturn(Optional.empty());

        AppException ex = assertThrows(AppException.class, () -> memberAdminService.deleteMember(99));
        assertEquals(AdminConstants.E_MEMBER_NOT_FOUND, ex.getErrorCode());
    }
}
