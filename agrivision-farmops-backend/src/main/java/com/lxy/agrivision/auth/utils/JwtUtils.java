package com.lxy.agrivision.auth.utils;

import com.lxy.agrivision.auth.config.JwtProperties;
import com.lxy.agrivision.auth.security.LoginUser;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtUtils {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtProperties properties;
    private final SecretKey secretKey;

    public JwtUtils(JwtProperties properties) {
        this.properties = properties;
        this.secretKey = Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
    }

    public GeneratedToken generateToken(LoginUser loginUser) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.getExpirationSeconds());
        String tokenId = UUID.randomUUID().toString().replace("-", "");

        String token = Jwts.builder()
                .issuer(properties.getIssuer())
                .subject(loginUser.getUsername())
                .id(tokenId)
                .claim("uid", loginUser.getUserId())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();

        return new GeneratedToken(token, tokenId, properties.getExpirationSeconds(), expiresAt.toEpochMilli());
    }

    public TokenClaims parseToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(secretKey)
                    .requireIssuer(properties.getIssuer())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
            Number userId = claims.get("uid", Number.class);
            return new TokenClaims(claims.getId(), userId.longValue(), claims.getSubject());
        } catch (RuntimeException exception) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "Token 无效或已过期");
        }
    }

    public String resolveToken(String authorizationHeader) {
        if (!StringUtils.hasText(authorizationHeader) || !authorizationHeader.startsWith(BEARER_PREFIX)) {
            return null;
        }
        String token = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        return StringUtils.hasText(token) ? token : null;
    }

    public record GeneratedToken(String token, String tokenId, long expiresIn, long expiresAt) {
    }

    public record TokenClaims(String tokenId, Long userId, String username) {
    }
}
