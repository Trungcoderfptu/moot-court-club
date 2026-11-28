package com.mootcourtclub.web.service.admin;

import com.mootcourtclub.web.dto.admin.ChangePasswordRequest;
import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.exception.AppException;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.util.AdminConstants;
import com.mootcourtclub.web.util.CommonConstants;
import com.mootcourtclub.web.util.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 72;
    private static final Pattern PASSWORD_STRENGTH_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$");

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void changePassword(String username, ChangePasswordRequest request) {
        if (request == null) {
            throw new AppException(CommonConstants.E_VALIDATION_FAILED, HttpStatus.BAD_REQUEST);
        }
        Validator.requireNonBlank(request.getCurrentPassword(), CommonConstants.E_REQUIRED_FIELD);
        Validator.requireNonBlank(request.getNewPassword(), CommonConstants.E_REQUIRED_FIELD);
        Validator.requireNonBlank(request.getConfirmPassword(), CommonConstants.E_REQUIRED_FIELD);
        validateNewPasswordStrength(request.getNewPassword());

        AdminUser adminUser = adminUserRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(CommonConstants.E_ACCESS_DENIED, HttpStatus.FORBIDDEN));

        if (!passwordEncoder.matches(request.getCurrentPassword(), adminUser.getPasswordHash())) {
            throw new AppException(AdminConstants.E_OLD_PASSWORD_INCORRECT, HttpStatus.BAD_REQUEST);
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new AppException(AdminConstants.E_PASSWORD_CONFIRM_MISMATCH, HttpStatus.BAD_REQUEST);
        }

        if (passwordEncoder.matches(request.getNewPassword(), adminUser.getPasswordHash())) {
            throw new AppException(AdminConstants.E_PASSWORD_SAME_AS_OLD, HttpStatus.BAD_REQUEST);
        }

        adminUser.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        adminUserRepository.save(adminUser);
        log.info("Admin user id={} changed password successfully", adminUser.getId());
    }

    private void validateNewPasswordStrength(String newPassword) {
        int len = newPassword.length();
        if (len < MIN_PASSWORD_LENGTH || len > MAX_PASSWORD_LENGTH
                || !PASSWORD_STRENGTH_PATTERN.matcher(newPassword).matches()) {
            throw new AppException(AdminConstants.E_PASSWORD_WEAK, HttpStatus.BAD_REQUEST);
        }
    }
}
