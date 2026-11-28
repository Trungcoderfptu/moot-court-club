package com.mootcourtclub.web.config;

import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private static final int MIN_BCRYPT_HASH_LENGTH = 59;

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        List<AdminUser> admins = adminUserRepository.findAll();
        for (AdminUser admin : admins) {
            String currentHash = admin.getPasswordHash();
            if (currentHash != null && !currentHash.isBlank() && !isBcryptHash(currentHash)) {
                admin.setPasswordHash(passwordEncoder.encode(currentHash));
                adminUserRepository.save(admin);
                log.info("Normalized password hash to BCrypt for admin user id={}", admin.getId());
            }
        }
    }

    private boolean isBcryptHash(String value) {
        if (value.length() < MIN_BCRYPT_HASH_LENGTH) {
            return false;
        }
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }
}
