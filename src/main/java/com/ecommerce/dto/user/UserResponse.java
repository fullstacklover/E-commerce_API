package com.ecommerce.dto.user;

import com.ecommerce.entity.Role;
import com.ecommerce.entity.User;


public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
