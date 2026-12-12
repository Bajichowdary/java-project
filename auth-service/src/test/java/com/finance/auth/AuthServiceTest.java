package com.finance.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

class AuthServiceTest {
    private UserRepository users;
    private PasswordEncoder passwordEncoder;
    private JwtEncoder jwtEncoder;
    private BCryptPasswordEncoder verifier;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        verifier = new BCryptPasswordEncoder(4);
        jwtEncoder = (JwtEncoderParameters parameters) -> Jwt.withTokenValue("signed-token")
                .header("alg", "HS256")
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(1800))
                .build();
        authService = new AuthService(users, passwordEncoder, jwtEncoder, Duration.ofMinutes(30));
    }

    @Test
    void registerNormalizesEmailHashesPasswordAndAssignsUserRole() {
        when(users.existsByEmail("person@example.com")).thenReturn(false);
        when(users.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(passwordEncoder.encode("correct-horse-battery"))
                .thenReturn(verifier.encode("correct-horse-battery"));

        AuthDtos.TokenResponse response = authService.register(
                new AuthDtos.Credentials(" Person@Example.com ", "correct-horse-battery"));

        assertThat(response.email()).isEqualTo("person@example.com");
        assertThat(response.accessToken()).isEqualTo("signed-token");
        assertThat(response.roles()).containsExactly("USER");
        org.mockito.ArgumentCaptor<AppUser> savedUser = org.mockito.ArgumentCaptor.forClass(AppUser.class);
        verify(users).save(savedUser.capture());
        assertThat(savedUser.getValue().getPasswordHash()).isNotEqualTo("correct-horse-battery");
        assertThat(verifier.matches("correct-horse-battery", savedUser.getValue().getPasswordHash())).isTrue();
        assertThat(savedUser.getValue().getRole()).isEqualTo(UserRole.USER);
    }

    @Test
    void loginUsesSameUnauthorizedResponseForUnknownEmail() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(
                new AuthDtos.Credentials("missing@example.com", "correct-horse-battery")))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(error -> assertThat(((ResponseStatusException) error).getStatusCode())
                        .isEqualTo(HttpStatus.UNAUTHORIZED));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
