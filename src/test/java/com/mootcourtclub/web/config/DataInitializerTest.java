package com.mootcourtclub.web.config;

import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.repository.AdminUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DataInitializerTest {

    @Mock
    private AdminUserRepository adminUserRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);

    @Test
    void run_shouldHashPlaintextPasswordsAndSkipExistingBcryptHashes() {
        String existingHash = passwordEncoder.encode("secret123");
        AdminUser plainAdmin = AdminUser.builder()
                .id(1)
                .username("admin")
                .email("admin@mootcourtclub.edu.vn")
                .passwordHash("admin")
                .fullName("Admin")
                .isActive(true)
                .build();
        AdminUser hashedAdmin = AdminUser.builder()
                .id(2)
                .username("editor")
                .email("editor@mootcourtclub.edu.vn")
                .passwordHash(existingHash)
                .fullName("Editor")
                .isActive(true)
                .build();

        when(adminUserRepository.findAll()).thenReturn(List.of(plainAdmin, hashedAdmin));

        DataInitializer initializer = new DataInitializer(adminUserRepository, passwordEncoder);
        initializer.run();

        assertTrue(plainAdmin.getPasswordHash().startsWith("$2a$10$"));
        assertTrue(passwordEncoder.matches("admin", plainAdmin.getPasswordHash()));
        assertEquals(existingHash, hashedAdmin.getPasswordHash());
        verify(adminUserRepository).save(plainAdmin);
        verify(adminUserRepository, never()).save(hashedAdmin);
    }

    @Test
    void run_shouldNotCreateDefaultUserWhenTableEmpty() {
        when(adminUserRepository.findAll()).thenReturn(Collections.emptyList());

        DataInitializer initializer = new DataInitializer(adminUserRepository, passwordEncoder);
        initializer.run();

        verify(adminUserRepository, never()).save(any());
    }
}
