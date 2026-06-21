package com.rentguard.config;

import io.minio.MinioClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO Client Bean 注册配置
 * 必须显式设置 region，否则签名URL的 X-Amz-Credential 参数格式错误
 */
@Configuration
public class MinioClientBeanConfig {

    private static final Logger log = LoggerFactory.getLogger(MinioClientBeanConfig.class);

    private final MinioClientConfig minioClientConfig;

    public MinioClientBeanConfig(MinioClientConfig minioClientConfig) {
        this.minioClientConfig = minioClientConfig;
    }

    @Bean
    public MinioClient minioClient() {
        String region = minioClientConfig.getRegion();
        // 兜底保护：配置缺失时使用 us-east-1
        if (region == null || region.isBlank()) {
            region = "us-east-1";
            log.warn("minio.region 未配置或为空，已使用默认值: {}", region);
        }
        log.info("MinIO Client 初始化 — endpoint={}, bucket={}, region={}",
                minioClientConfig.getEndpoint(), minioClientConfig.getBucket(), region);
        return MinioClient.builder()
                .endpoint(minioClientConfig.getEndpoint())
                .credentials(minioClientConfig.getAccessKey(), minioClientConfig.getSecretKey())
                .region(region)
                .build();
    }
}
