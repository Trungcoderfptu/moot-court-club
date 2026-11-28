package com.mootcourtclub.web.service;

import com.mootcourtclub.web.entity.AdminUser;
import com.mootcourtclub.web.repository.AdminUserRepository;
import com.mootcourtclub.web.util.AdminConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final AdminUserRepository adminUserRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        String normalized = identifier != null ? identifier.trim() : "";
        if (normalized.isEmpty()) {
            throw new UsernameNotFoundException(AdminConstants.E_INVALID_CREDENTIALS);
        }

        AdminUser adminUser = adminUserRepository.findByUsernameOrEmail(normalized, normalized)
                .orElseThrow(() -> new UsernameNotFoundException(AdminConstants.E_INVALID_CREDENTIALS));

        boolean enabled = Boolean.TRUE.equals(adminUser.getIsActive());

        return User.withUsername(adminUser.getUsername())
                .password(adminUser.getPasswordHash())
                .roles("ADMIN")
                .disabled(!enabled)
                .build();
    }
}
