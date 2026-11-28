package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.repository.AdminUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private AdminUserRepository adminUserRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldSupportBothUsernameAndEmail() {
        AdminUser admin = AdminUser.builder()
                .id(1)
                .username("admin")
                .email("admin@mootcourtclub.edu.vn")
                .passwordHash("$2a$10$dummyhash")
                .fullName("Admin")
                .isActive(true)
                .build();

        when(adminUserRepository.findByUsernameOrEmail("admin", "admin")).thenReturn(Optional.of(admin));
        when(adminUserRepository.findByUsernameOrEmail("admin@mootcourtclub.edu.vn", "admin@mootcourtclub.edu.vn"))
                .thenReturn(Optional.of(admin));

        UserDetails byUsername = userDetailsService.loadUserByUsername(" admin ");
        UserDetails byEmail = userDetailsService.loadUserByUsername("admin@mootcourtclub.edu.vn");

        assertEquals("admin", byUsername.getUsername());
        assertTrue(byUsername.isEnabled());
        assertTrue(byUsername.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority())));
        assertEquals("admin", byEmail.getUsername());
    }

    @Test
    void loadUserByUsername_shouldMarkDisabledWhenInactiveAndThrowWhenMissing() {
        AdminUser inactiveAdmin = AdminUser.builder()
                .id(2)
                .username("locked")
                .email("locked@mootcourtclub.edu.vn")
                .passwordHash("$2a$10$dummyhash")
                .fullName("Locked")
                .isActive(false)
                .build();

        when(adminUserRepository.findByUsernameOrEmail("locked", "locked")).thenReturn(Optional.of(inactiveAdmin));
        when(adminUserRepository.findByUsernameOrEmail("unknown", "unknown")).thenReturn(Optional.empty());

        UserDetails lockedDetails = userDetailsService.loadUserByUsername("locked");
        assertFalse(lockedDetails.isEnabled());

        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("unknown"));
        assertThrows(UsernameNotFoundException.class, () -> userDetailsService.loadUserByUsername("   "));
    }
}
