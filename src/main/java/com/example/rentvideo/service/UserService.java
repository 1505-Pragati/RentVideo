package com.example.rentvideo.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.rentvideo.dto.RegisterRequest;
import com.example.rentvideo.dto.UserResponse;
import com.example.rentvideo.entity.AppUser;
import com.example.rentvideo.entity.Role;
import com.example.rentvideo.exception.ForbiddenOperationException;
import com.example.rentvideo.exception.ResourceConflictException;
import com.example.rentvideo.exception.ResourceNotFoundException;
import com.example.rentvideo.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request, boolean adminCaller) {
        Role role = request.role() == null ? Role.CUSTOMER : request.role();
        if (role == Role.ADMIN && !adminCaller) {
            throw new ForbiddenOperationException("Only an ADMIN can register another ADMIN");
        }

        String email = normalizeEmail(request.email());
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ResourceConflictException("An account with this email already exists");
        }

        AppUser user = new AppUser(email, passwordEncoder.encode(request.password()),
                request.firstName().trim(), request.lastName().trim(), role);
        return UserResponse.from(users.save(user));
    }

    @Transactional(readOnly = true)
    public UserResponse findResponseByEmail(String email) {
        AppUser user = users.findByEmailIgnoreCase(normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User", email));
        return UserResponse.from(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
