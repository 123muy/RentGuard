package com.rentguard.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性
 * 从 application.yml 中读取 jwt.* 配置项
 */
@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtConfig {

    /**
     * JWT 签名密钥（HMAC-SHA256）
     */
    private String secret;

    /**
     * Token 过期时间（毫秒），默认2小时
     */
    private Long expiration;

    /**
     * Token 续期阈值（毫秒），剩余时间少于此时自动续期
     */
    private Long refreshThreshold;

    /**
     * Token 在请求头中的名称
     */
    private String header;

    /**
     * Token 前缀（如 "Bearer "）
     */
    private String tokenPrefix;
}
