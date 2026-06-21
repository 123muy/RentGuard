package com.rentguard.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

/**
 * MinIO 客户端配置
 * 从 application.yml 中读取 minio.* 配置项
 */
@Data
@Component
@ConfigurationProperties(prefix = "minio")
public class MinioClientConfig {

    /** MinIO 服务端点地址 */
    private String endpoint;

    /** MinIO 访问密钥 */
    private String accessKey;

    /** MinIO 密钥 */
    private String secretKey;

    /** MinIO 存储桶名称 */
    private String bucket;

    /** 区域标识（签名URL必需） */
    private String region;

    /** 是否使用 HTTPS 连接 */
    private Boolean secure;

    /** 预签名URL有效期（秒），默认7天 */
    private Integer presignedExpiry;
}
