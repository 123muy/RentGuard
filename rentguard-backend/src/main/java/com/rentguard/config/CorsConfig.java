package com.rentguard.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置
 * 全局 CORS 映射，SecurityConfig 中也有 CorsConfigurationSource
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")       // 匹配后端全部接口路径
                .allowedOriginPatterns("*")  // 允许所有前端域名访问
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许这5种请求方式
                .allowedHeaders("*")     // 允许前端携带任意请求头（比如JWT Token的Authorization头）
                .allowCredentials(true) // 允许携带Cookie、登录凭证、WebSocket身份信息
                .maxAge(3600);          // 预检OPTIONS请求缓存1小时，减少重复预检
    }
}