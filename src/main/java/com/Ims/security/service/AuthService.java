
package com.Ims.security.service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Ims.security.dto.AuthResponse;
import com.Ims.security.dto.LoginRequest;
import com.Ims.security.dto.RegisterRequest;
import com.Ims.security.entity.RefreshToken;
import com.Ims.security.entity.Role;
import com.Ims.security.entity.User;
import com.Ims.security.exception.AccountDisabledException;
import com.Ims.security.exception.InvalidCredentialsException;
import com.Ims.security.repository.RefreshTokenRepository;
import com.Ims.security.repository.UserRepository;
import com.Ims.security.security.JwtService;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // User Registration
    public String register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        user.setRole(Role.STUDENT);
        user.setEnabled(true);
        user.setAccountLocked(false);
        user.setFailedLoginAttempts(0);

        userRepository.save(user);

        return "User registered successfully";
    }

    // User Login
@Transactional(noRollbackFor = InvalidCredentialsException.class)
public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new  RuntimeException("Invalid email or password"));

        if (!user.isEnabled()) {
            throw new AccountDisabledException("Account is disabled");
        }

        if (user.isAccountLocked()) {
            throw new RuntimeException(
                    "Account is locked. Contact administrator.");
        }

        // Verify password using BCrypt
        if (!passwordEncoder.matches(
                request.getPassword(), user.getPassword())) {

            int attempts = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(attempts);

            // Lock account after 5 failed attempts
            if (attempts >= 5) {
                user.setAccountLocked(true);
                user.setLockTime(LocalDateTime.now());
            }

            userRepository.save(user);

            throw new InvalidCredentialsException("Invalid email or password");
        }

        // Reset failed attempts after successful login
        user.setFailedLoginAttempts(0);
        userRepository.save(user);

        // Generate JWT tokens
        String accessToken =
                jwtService.generateAccessToken(user.getEmail());

        String refreshToken =
                jwtService.generateRefreshToken(user.getEmail());

        // Store hashed refresh token in database
        RefreshToken tokenEntity = new RefreshToken();

        tokenEntity.setTokenHash(jwtService.hashToken(refreshToken));
        tokenEntity.setUser(user);

        LocalDateTime expiryDate = jwtService
                .extractExpiration(refreshToken)
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        tokenEntity.setExpiryDate(expiryDate);
        tokenEntity.setRevoked(false);

        refreshTokenRepository.save(tokenEntity);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer"
        );
    }

    // Refresh Access Token
    @Transactional
    public AuthResponse refreshAccessToken(String refreshToken) {

        String email;

        try {
            email = jwtService.extractEmail(refreshToken);

            if (!jwtService.isRefreshTokenValid(refreshToken, email)) {
                throw new RuntimeException(
                        "Invalid or expired refresh token");
            }

        } catch (Exception ex) {
            throw new RuntimeException(
                    "Invalid or expired refresh token");
        }

        // Find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (!user.isEnabled() || user.isAccountLocked()) {
            throw new AccountDisabledException(
                    "User account is disabled or locked");
        }

        // Hash incoming refresh token
        String tokenHash = jwtService.hashToken(refreshToken);

        // Verify token exists in database
        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new RuntimeException("Refresh token not found"));

        if (storedToken.isRevoked()
                || !storedToken.getExpiryDate().isAfter(LocalDateTime.now())) {

            throw new RuntimeException(
                    "Refresh token expired or revoked");
        }

        // Revoke old refresh token
        storedToken.setRevoked(true);
        refreshTokenRepository.save(storedToken);

        // Generate new token pair
        String newAccessToken =
                jwtService.generateAccessToken(user.getEmail());

        String newRefreshToken =
                jwtService.generateRefreshToken(user.getEmail());

        // Store new refresh token hash
        RefreshToken newTokenEntity = new RefreshToken();

        newTokenEntity.setTokenHash(
                jwtService.hashToken(newRefreshToken));

        newTokenEntity.setUser(user);

        LocalDateTime expiryDate = jwtService
                .extractExpiration(newRefreshToken)
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();

        newTokenEntity.setExpiryDate(expiryDate);
        newTokenEntity.setRevoked(false);

        refreshTokenRepository.save(newTokenEntity);

        return new AuthResponse(
                newAccessToken,
                newRefreshToken,
                "Bearer"
        );
    }

    // Logout User
    @Transactional
    public String logout(String refreshToken) {

        String tokenHash = jwtService.hashToken(refreshToken);

        Optional<RefreshToken> tokenOptional =
                refreshTokenRepository.findByTokenHash(tokenHash);

        if (tokenOptional.isEmpty()) {
            throw new RuntimeException("Refresh token not found");
        }

        RefreshToken token = tokenOptional.get();

        if (token.isRevoked()) {
            throw new RuntimeException("Refresh token already revoked");
        }

        token.setRevoked(true);
        refreshTokenRepository.save(token);

        return "Logout successful. Refresh token revoked.";
    }
}
