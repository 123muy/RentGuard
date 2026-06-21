package com.rentguard.common.utils;

import com.rentguard.config.JwtConfig;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SecurityException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * Token 生成、解析、校验，使用 HMAC-SHA 算法
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    private static final String CLAIM_USER_ID = "userId";

    private final JwtConfig jwtConfig;

    private SecretKey secretKey;

    public JwtUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    private SecretKey getSecretKey() {
        if (secretKey == null) {
            byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);
            log.info("[JWT-UTIL] Creating secret key, length={} bytes, secret starts with: {}",
                    keyBytes.length,
                    jwtConfig.getSecret().substring(0, Math.min(10, jwtConfig.getSecret().length())));
            secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }

    // ==================== Token Generation ====================

    public String generateToken(Long userId, String username) {
        return generateToken(userId, username, new HashMap<>());
    }

    public String generateToken(Long userId, String username, Map<String, Object> extraClaims) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + jwtConfig.getExpiration());

        return Jwts.builder()
                .claims()
                .add(CLAIM_USER_ID, userId)
                .add(extraClaims)
                .and()
                .subject(username)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    public String refreshToken(String oldToken) {
        try {
            Claims claims = parseToken(oldToken);
            Long userId = claims.get(CLAIM_USER_ID, Long.class);
            String username = claims.getSubject();
            return generateToken(userId, username);
        } catch (Exception e) {
            log.warn("[JWT-UTIL] Token refresh failed: {}", e.getMessage());
            return null;
        }
    }

    // ==================== Token Parsing ====================

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            Object raw = claims.get(CLAIM_USER_ID);
            log.info("[JWT-UTIL] Raw userId claim: value={}, type={}", raw, raw != null ? raw.getClass().getName() : "null");
            // Use Number conversion to handle Integer/Long type mismatch
            if (raw instanceof Number) {
                return ((Number) raw).longValue();
            }
            return claims.get(CLAIM_USER_ID, Long.class);
        } catch (Exception e) {
            log.error("[JWT-UTIL] Failed to get userId from token: {}", e.getMessage(), e);
            return null;
        }
    }

    public String getUsernameFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("[JWT-UTIL] Failed to get username from token: {}", e.getMessage());
            return null;
        }
    }

    public Date getExpirationFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("[JWT-UTIL] Failed to get expiration: {}", e.getMessage());
            return null;
        }
    }

    // ==================== Token Validation ====================

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (SecurityException e) {
            log.error("[JWT-UTIL] JWT signature validation FAILED: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("[JWT-UTIL] JWT malformed: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("[JWT-UTIL] JWT expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("[JWT-UTIL] JWT unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("[JWT-UTIL] JWT illegal argument: {}", e.getMessage());
        } catch (Exception e) {
            log.error("[JWT-UTIL] JWT validation unexpected error: {}", e.getMessage(), e);
        }
        return false;
    }

    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpirationFromToken(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    public long getRemainingTime(String token) {
        try {
            Date expiration = getExpirationFromToken(token);
            if (expiration != null) {
                long remaining = expiration.getTime() - System.currentTimeMillis();
                return Math.max(remaining, 0);
            }
        } catch (Exception e) {
            log.debug("[JWT-UTIL] Could not get remaining time: {}", e.getMessage());
        }
        return 0;
    }

    public boolean shouldRefresh(String token) {
        return getRemainingTime(token) < jwtConfig.getRefreshThreshold();
    }
}