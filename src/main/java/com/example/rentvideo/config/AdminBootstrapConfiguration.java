package com.example.rentvideo.config;

import java.util.Locale;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;

import com.example.rentvideo.entity.AppUser;
import com.example.rentvideo.entity.Role;
import com.example.rentvideo.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;

@Configuration
public class AdminBootstrapConfiguration {
    @Bean
    public ApplicationRunner bootstrapAdmin(
            UserRepository users,
            PasswordEncoder passwordEncoder,
            @Value("${rentvideo.bootstrap-admin.enabled:false}") boolean enabled,
            @Value("${rentvideo.bootstrap-admin.email:}") String configuredEmail,
            @Value("${rentvideo.bootstrap-admin.password:}") String password,
            @Value("${rentvideo.bootstrap-admin.first-name:}") String firstName,
            @Value("${rentvideo.bootstrap-admin.last-name:}") String lastName) {
        return arguments -> {
            if (!enabled) {
                return;
            }
            if (!StringUtils.hasText(configuredEmail) || !StringUtils.hasText(password)
                    || !StringUtils.hasText(firstName) || !StringUtils.hasText(lastName)) {
                throw new IllegalStateException(
                        "All bootstrap ADMIN environment values must be set when bootstrap is enabled");
            }

            String email = configuredEmail.trim().toLowerCase(Locale.ROOT);
            var existingUser = users.findByEmailIgnoreCase(email);
            if (existingUser.isPresent()) {
                if (existingUser.get().getRole() != Role.ADMIN) {
                    throw new IllegalStateException("Bootstrap email belongs to a non-ADMIN account");
                }
                return;
            }

            users.save(new AppUser(email, passwordEncoder.encode(password),
                    firstName.trim(), lastName.trim(), Role.ADMIN));
        };
    }
}
