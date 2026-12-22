package com.Ims.security;

import com.Ims.security.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setup() {
        jwtService = new JwtService();

        ReflectionTestUtils.setField(
                jwtService,
                "jwtSecret",
                "VGhpc0lzQVN1cGVyU2VjcmV0S2V5Rm9ySldUU2lnbmluZzEyMzQ1Njc4OTA="
        );

        ReflectionTestUtils.setField(
                jwtService, "accessTokenExpiration", 900000L
        );

        ReflectionTestUtils.setField(
                jwtService, "refreshTokenExpiration", 604800000L
        );
    }

    @Test
    void accessTokenShouldBeValid() {
        String token =
                jwtService.generateAccessToken("student@test.com");

        assertTrue(
                jwtService.isAccessTokenValid(
                        token, "student@test.com"
                )
        );
    }

    @Test
    void refreshTokenShouldNotBeAcceptedAsAccessToken() {
        String token =
                jwtService.generateRefreshToken("student@test.com");

        assertFalse(
                jwtService.isAccessTokenValid(
                        token, "student@test.com"
                )
        );
    }

    @Test
    void wrongEmailShouldFailValidation() {
        String token =
                jwtService.generateAccessToken("student@test.com");

        assertFalse(
                jwtService.isAccessTokenValid(
                        token, "admin@test.com"
                )
        );
    }

    @Test
    void tokenHashShouldBeConsistent() {
        String token = "sample-refresh-token";

        assertEquals(
                jwtService.hashToken(token),
                jwtService.hashToken(token)
        );
    }
}