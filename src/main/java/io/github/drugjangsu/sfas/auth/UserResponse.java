package io.github.drugjangsu.sfas.auth;

import io.github.drugjangsu.sfas.user.Role;
import io.github.drugjangsu.sfas.user.User;

import java.util.Set;

public record UserResponse(
        Long id,
        String username,
        String displayName,
        Set<Role> roles
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRoles());
    }
}