package io.github.drugjangsu.sfas.auth;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.nio.charset.StandardCharsets;

public record SignupRequest(
        @NotBlank @Pattern(regexp = "[a-z0-9_]{4,30}") String username,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Size(max = 30) String displayName
) {
    // BCrypt는 72바이트를 넘는 비밀번호를 받지 않는다. 글자 수가 아니라 바이트로 센다
    @AssertTrue
    public boolean isPasswordWithin72Bytes() {
        if (password != null) {
            return password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }
        return true;
    }
}