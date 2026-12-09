package com.udayan.hirehub.dto;

import com.udayan.hirehub.model.Role;
import com.udayan.hirehub.model.User;

// What we send to the browser about a user (never the password hash)
public record UserResponse(Long id, String name, String email, Role role) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
