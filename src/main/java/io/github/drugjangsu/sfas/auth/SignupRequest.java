package io.github.drugjangsu.sfas.auth;

public record SignupRequest(
        String username,
        String password,
        String displayName
) {
}