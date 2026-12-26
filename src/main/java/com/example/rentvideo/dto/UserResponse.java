package com.example.rentvideo.dto;

import com.example.rentvideo.entity.AppUser;
import com.example.rentvideo.entity.Role;

public record UserResponse(Long id, String email, String firstName, String lastName, Role role) {
    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(),
                user.getRole());
    }
}
