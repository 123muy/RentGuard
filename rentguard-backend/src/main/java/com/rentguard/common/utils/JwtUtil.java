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
 * JWT（JSON Web Token）工具类
 *
 * JWT 是一种紧凑的、URL安全的令牌格式，用于在各方之间安全地传输声明信息
 *
 * 核心功能：
 * 1. Token 生成：根据用户信息生成 JWT
 * 2. Token 解析：从 JWT 中提取用户信息
 * 3. Token 校验：验证 JWT 的有效性（签名、过期、格式等）
 * 4. Token 刷新：在过期前生成新 Token
 *
 * 算法：HMAC-SHA（对称加密），使用密钥对 JWT 进行签名
 */
@Component
public class JwtUtil {

    private static final Logger log = LoggerFactory.getLogger(JwtUtil.class);

    /**
     * JWT 中存储用户ID的声明键名
     */
    private static final String CLAIM_USER_ID = "userId";

    private final JwtConfig jwtConfig;

    /**
     * 密钥缓存（单例模式，避免重复创建）
     */
    private SecretKey secretKey;

    public JwtUtil(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    // ==================== 密钥管理 ====================

    /**
     * 获取 HMAC-SHA 密钥（懒加载 + 单例）
     *
     * 为什么使用懒加载？
     * 1. 避免在应用启动时就创建密钥
     * 2. 只有在第一次使用时才初始化
     * 3. 确保密钥配置已完全加载
     *
     * 密钥要求：
     * - HMAC-SHA256: 至少 32 字节（256位）
     * - HMAC-SHA384: 至少 48 字节（384位）
     * - HMAC-SHA512: 至少 64 字节（512位）
     *
     * @return SecretKey 实例
     */
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            // 将字符串密钥转为字节数组
            byte[] keyBytes = jwtConfig.getSecret().getBytes(StandardCharsets.UTF_8);

            log.info("[JWT-UTIL] 创建密钥, 长度={} 字节, 密钥前缀: {}",
                    keyBytes.length,
                    jwtConfig.getSecret().substring(0, Math.min(10, jwtConfig.getSecret().length())));

            // 使用 HMAC-SHA 算法生成密钥
            // Keys.hmacShaKeyFor() 会自动选择适当的算法（基于密钥长度）
            secretKey = Keys.hmacShaKeyFor(keyBytes);
        }
        return secretKey;
    }

    // ==================== Token 生成 ====================

    /**
     * 生成 Token（基础版本）
     *
     * @param userId   用户ID
     * @param username 用户名
     * @return JWT 字符串
     */
    public String generateToken(Long userId, String username) {
        return generateToken(userId, username, new HashMap<>());
    }

    /**
     * 生成 Token（带额外声明）
     *
     * JWT 结构：
     * Header（头部）: 算法和令牌类型
     * Payload（载荷）: 声明数据（用户信息、过期时间等）
     * Signature（签名）: 对 Header + Payload 进行签名
     *
     * @param userId       用户ID
     * @param username     用户名
     * @param extraClaims  额外的声明数据（如角色、权限等）
     * @return JWT 字符串
     */
    public String generateToken(Long userId, String username, Map<String, Object> extraClaims) {
        // 当前时间
        Date now = new Date();

        // 过期时间 = 当前时间 + 配置的过期时长
        Date expiration = new Date(now.getTime() + jwtConfig.getExpiration());

        return Jwts.builder()
                // 设置 Claims（声明/载荷）
                .claims()
                // 添加用户ID到声明中
                .add(CLAIM_USER_ID, userId)
                // 添加额外声明（如角色、权限等）
                .add(extraClaims)
                .and()
                // 设置主题（通常为用户名或用户标识）
                .subject(username)
                // 签发时间
                .issuedAt(now)
                // 过期时间
                .expiration(expiration)
                // 签名（使用 HMAC-SHA 算法）
                .signWith(getSecretKey())
                // 生成紧凑的 JWT 字符串
                .compact();
    }

    /**
     * 刷新 Token（在旧 Token 有效期内生成新 Token）
     *
     * 使用场景：用户登录态延长，无需重新登录
     *
     * @param oldToken 旧的 JWT
     * @return 新的 JWT，刷新失败返回 null
     */
    public String refreshToken(String oldToken) {
        try {
            // 从旧 Token 中解析出用户信息
            Claims claims = parseToken(oldToken);
            Long userId = claims.get(CLAIM_USER_ID, Long.class);
            String username = claims.getSubject();

            // 使用相同用户信息生成新 Token
            return generateToken(userId, username);
        } catch (Exception e) {
            log.warn("[JWT-UTIL] Token 刷新失败: {}", e.getMessage());
            return null;
        }
    }

    // ==================== Token 解析 ====================

    /**
     * 解析 JWT，获取所有声明（Claims）
     *
     * Claims 是 JWT 的载荷部分，包含了所有声明数据
     *
     * @param token JWT 字符串
     * @return Claims 对象
     * @throws ExpiredJwtException 如果 Token 已过期
     * @throws SecurityException 如果签名验证失败
     * @throws MalformedJwtException 如果 Token 格式错误
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                // 设置验证密钥
                .verifyWith(getSecretKey())
                .build()
                // 解析签名后的 JWT
                .parseSignedClaims(token)
                // 获取载荷（Claims）
                .getPayload();
    }

    /**
     * 从 Token 中获取用户ID
     *
     * 注意：处理了 Integer/Long 类型不一致的问题
     * 因为 JSON 解析时，数字可能被解析为 Integer 或 Long
     *
     * @param token JWT
     * @return 用户ID，解析失败返回 null
     */
    public Long getUserIdFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            Object raw = claims.get(CLAIM_USER_ID);

            log.info("[JWT-UTIL] 原始 userId 声明: value={}, type={}",
                    raw, raw != null ? raw.getClass().getName() : "null");

            // 处理数字类型转换（Integer -> Long）
            if (raw instanceof Number) {
                return ((Number) raw).longValue();
            }

            // 直接转换为 Long
            return claims.get(CLAIM_USER_ID, Long.class);
        } catch (Exception e) {
            log.error("[JWT-UTIL] 从 Token 获取 userId 失败: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token JWT
     * @return 用户名，解析失败返回 null
     */
    public String getUsernameFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getSubject();
        } catch (Exception e) {
            log.error("[JWT-UTIL] 从 Token 获取用户名失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 从 Token 中获取过期时间
     *
     * @param token JWT
     * @return 过期时间，解析失败返回 null
     */
    public Date getExpirationFromToken(String token) {
        try {
            Claims claims = parseToken(token);
            return claims.getExpiration();
        } catch (Exception e) {
            log.error("[JWT-UTIL] 获取过期时间失败: {}", e.getMessage());
            return null;
        }
    }

    // ==================== Token 校验 ====================

    /**
     * 验证 Token 是否有效
     *
     * 检查项目：
     * 1. 签名是否正确（防止篡改）
     * 2. Token 格式是否正确
     * 3. Token 是否过期
     * 4. Token 算法是否支持
     *
     * @param token JWT
     * @return true-有效，false-无效
     */
    public boolean validateToken(String token) {
        try {
            // 尝试解析 Token，如果解析成功则说明有效
            parseToken(token);
            return true;
        } catch (SecurityException e) {
            // 签名验证失败（Token 被篡改）
            log.error("[JWT-UTIL] JWT 签名验证失败: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            // Token 格式错误（不是有效的 JWT）
            log.error("[JWT-UTIL] JWT 格式错误: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            // Token 已过期
            log.error("[JWT-UTIL] JWT 已过期: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            // 不支持的 JWT 算法
            log.error("[JWT-UTIL] JWT 算法不支持: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            // 非法参数（如 Token 为空）
            log.error("[JWT-UTIL] JWT 参数非法: {}", e.getMessage());
        } catch (Exception e) {
            // 其他未预期的错误
            log.error("[JWT-UTIL] JWT 验证出现未预期错误: {}", e.getMessage(), e);
        }
        return false;
    }

    /**
     * 检查 Token 是否已过期
     *
     * @param token JWT
     * @return true-已过期，false-未过期
     */
    public boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpirationFromToken(token);
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            // 解析失败，视为已过期
            return true;
        }
    }

    /**
     * 获取 Token 剩余有效时间（毫秒）
     *
     * 用途：
     * 1. 前端展示登录剩余时间
     * 2. 判断是否需要刷新 Token
     *
     * @param token JWT
     * @return 剩余毫秒数，至少为 0
     */
    public long getRemainingTime(String token) {
        try {
            Date expiration = getExpirationFromToken(token);
            if (expiration != null) {
                long remaining = expiration.getTime() - System.currentTimeMillis();
                return Math.max(remaining, 0);
            }
        } catch (Exception e) {
            log.debug("[JWT-UTIL] 无法获取剩余时间: {}", e.getMessage());
        }
        return 0;
    }

    /**
     * 判断是否应该刷新 Token
     *
     * 刷新策略：当剩余时间小于刷新阈值时，建议刷新
     * 例如：Token 有效期 2 小时，刷新阈值为 30 分钟
     *      当剩余 < 30 分钟时，应该刷新 Token
     *
     * @param token JWT
     * @return true-应该刷新，false-不需要刷新
     */
    public boolean shouldRefresh(String token) {
        return getRemainingTime(token) < jwtConfig.getRefreshThreshold();
    }
}