package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ChangePasswordRequest;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminAuthServiceTest {

    @Mock
    private AdminUserRepository adminUserRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
    private AdminAuthService adminAuthService;
    private AdminUser adminUser;

    @BeforeEach
    void setUp() {
        adminAuthService = new AdminAuthService(adminUserRepository, passwordEncoder);
        adminUser = AdminUser.builder()
                .id(1)
                .username("admin")
                .email("admin@mootcourtclub.edu.vn")
                .passwordHash(passwordEncoder.encode("OldPass123"))
                .fullName("Admin")
                .isActive(true)
                .build();
    }

    @Test
    void changePassword_shouldEncodeAndSaveWhenRequestValid() {
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass123", "NewPass456", "NewPass456");

        adminAuthService.changePassword("admin", request);

        assertTrue(passwordEncoder.matches("NewPass456", adminUser.getPasswordHash()));
        verify(adminUserRepository).save(adminUser);
    }

    @Test
    void changePassword_shouldThrowE103WhenOldPasswordIncorrect() {
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        ChangePasswordRequest request = new ChangePasswordRequest("WrongPass1", "NewPass456", "NewPass456");

        AppException ex = assertThrows(AppException.class, () -> adminAuthService.changePassword("admin", request));

        assertEquals(AdminConstants.E_OLD_PASSWORD_INCORRECT, ex.getErrorCode());
        verify(adminUserRepository, never()).save(any());
    }

    @Test
    void changePassword_shouldThrowE104WhenConfirmMismatch() {
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass123", "NewPass456", "OtherPass456");

        AppException ex = assertThrows(AppException.class, () -> adminAuthService.changePassword("admin", request));

        assertEquals(AdminConstants.E_PASSWORD_CONFIRM_MISMATCH, ex.getErrorCode());
        verify(adminUserRepository, never()).save(any());
    }

    @Test
    void changePassword_shouldThrowE105WhenNewPasswordSameAsOld() {
        when(adminUserRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass123", "OldPass123", "OldPass123");

        AppException ex = assertThrows(AppException.class, () -> adminAuthService.changePassword("admin", request));

        assertEquals(AdminConstants.E_PASSWORD_SAME_AS_OLD, ex.getErrorCode());
        verify(adminUserRepository, never()).save(any());
    }

    @Test
    void changePassword_shouldThrowE119WhenNewPasswordTooWeak() {
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass123", "weakpass", "weakpass");

        AppException ex = assertThrows(AppException.class, () -> adminAuthService.changePassword("admin", request));

        assertEquals(AdminConstants.E_PASSWORD_WEAK, ex.getErrorCode());
        verify(adminUserRepository, never()).save(any());
    }

    @Test
    void changePassword_shouldThrowE007WhenUserNotFound() {
        when(adminUserRepository.findByUsername("missing")).thenReturn(Optional.empty());
        ChangePasswordRequest request = new ChangePasswordRequest("OldPass123", "NewPass456", "NewPass456");

        AppException ex = assertThrows(AppException.class, () -> adminAuthService.changePassword("missing", request));

        assertEquals(CommonConstants.E_ACCESS_DENIED, ex.getErrorCode());
    }
}
