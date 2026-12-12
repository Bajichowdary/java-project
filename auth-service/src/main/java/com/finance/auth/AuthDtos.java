package com.finance.auth;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {
    private AuthDtos() {
    }

    public record Credentials(
            @NotBlank @Email @Size(max = 320) String email,
            @NotBlank @Size(min = 12, max = 72) String password) {
    }

    public record TokenResponse(
            String accessToken,
            String tokenType,
            Instant expiresAt,
            UUID userId,
            String email,
            List<String> roles) {
    }

    public record UserResponse(UUID userId, String email, List<String> roles) {
    }
}
