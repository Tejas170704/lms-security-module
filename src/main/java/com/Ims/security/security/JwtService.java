
package com.Ims.security.security;

import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HexFormat;
import java.security.MessageDigest;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${app.jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }
    // Generate access token
    public String generateAccessToken(String email) {
        return generateToken(
            email, accessTokenExpiration, "access"
        );
    }


public String hashToken(String token) {
    try {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException ex) {
        throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
    }
}

public Date extractExpiration(String token) {
    return extractAllClaims(token).getExpiration();
}


    // Generate refresh token
    public String generateRefreshToken(String email) {
        return generateToken(
            email, refreshTokenExpiration, "refresh"
        );
    }

    private String generateToken(
            String email, long expiration, String tokenType) {

        Date issuedAt = new Date();
        Date expiryDate = new Date(
            issuedAt.getTime() + expiration
        );

        return Jwts.builder()
                .subject(email)
                .claim("token_type", tokenType)
                .issuedAt(issuedAt)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }
      // Extract email from token
    public String extractEmail(String token) {
        return extractAllClaims(token).getSubject();
    }
     // Validate token
    public boolean isAccessTokenValid(
            String token, String email) {

        return isTokenValid(token, email, "access");
    }

    public boolean isRefreshTokenValid(
            String token, String email) {

        return isTokenValid(token, email, "refresh");
    }

    private boolean isTokenValid(
            String token, String email, String expectedType) {

        try {
            Claims claims = extractAllClaims(token);

            String tokenEmail = claims.getSubject();
            String tokenType = claims.get("token_type", String.class);

            return tokenEmail != null
                    && tokenEmail.equals(email)
                    && expectedType.equals(tokenType)
                    && claims.getExpiration().after(new Date());

        } catch (Exception ex) {
            return false;
        }
    }
 // Extract token claims

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
