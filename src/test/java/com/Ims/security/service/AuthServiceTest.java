
package com.Ims.security.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.Ims.security.dto.AuthResponse;
import com.Ims.security.dto.LoginRequest;
import com.Ims.security.entity.User;
import com.Ims.security.exception.InvalidCredentialsException;
import com.Ims.security.repository.RefreshTokenRepository;
import com.Ims.security.repository.UserRepository;
import com.Ims.security.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private User user;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setName("Lock Test");
        user.setEmail("locktest@example.com");
        user.setPassword("encodedPassword");
        user.setFailedLoginAttempts(0);
        user.setAccountLocked(false);
        user.setEnabled(true);

        loginRequest = new LoginRequest();
        loginRequest.setEmail("locktest@example.com");
        loginRequest.setPassword("WrongPassword");
    }

    // Test 1: Account should lock after five incorrect attempts
    @Test
    void shouldLockAccountAfterFiveFailedAttempts() {

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(any(), any()))
                .thenReturn(false);

        for (int i = 1; i <= 5; i++) {

            assertThrows(
                    InvalidCredentialsException.class,
                    () -> authService.login(loginRequest)
            );
        }

        assertEquals(5, user.getFailedLoginAttempts());
        assertTrue(user.isAccountLocked());
        assertNotNull(user.getLockTime());

        verify(userRepository, times(5)).save(user);
    }

    // Test 2: Locked account should not be allowed to log in
    @Test
    void shouldRejectLoginWhenAccountIsLocked() {

        user.setAccountLocked(true);
        user.setFailedLoginAttempts(5);
        user.setLockTime(LocalDateTime.now());

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        assertThrows(
                RuntimeException.class,
                () -> authService.login(loginRequest)
        );

        verify(passwordEncoder, never()).matches(any(), any());
        verify(refreshTokenRepository, never()).save(any());
    }

    // Test 3: Successful login should reset failed attempts
    @Test
    void shouldResetFailedAttemptsAfterSuccessfulLogin() {

        user.setFailedLoginAttempts(3);

        loginRequest.setPassword("CorrectPassword");

        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(
                "CorrectPassword", "encodedPassword"))
                .thenReturn(true);

        when(jwtService.generateAccessToken(user.getEmail()))
                .thenReturn("access-token");

        when(jwtService.generateRefreshToken(user.getEmail()))
                .thenReturn("refresh-token");

        when(jwtService.hashToken("refresh-token"))
                .thenReturn("hashed-refresh-token");

        when(jwtService.extractExpiration("refresh-token"))
                .thenReturn(new Date(System.currentTimeMillis() + 3600000));

        AuthResponse response = authService.login(loginRequest);

        assertNotNull(response);
        assertEquals(0, user.getFailedLoginAttempts());
        assertFalse(user.isAccountLocked());

        verify(userRepository).save(user);
        verify(refreshTokenRepository).save(any());
    }
}
