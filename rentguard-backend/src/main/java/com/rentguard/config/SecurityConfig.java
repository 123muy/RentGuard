package com.rentguard.config;

import com.rentguard.filter.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * RentGuard租房平台 SpringSecurity全局安全配置
 * 核心方案：JWT无状态Token认证，不使用Session
 * 配套功能：跨域CORS放行、接口权限拦截、Swagger文档放行、WebSocket放行
 * 关联前端逻辑：前端axios请求拦截器自动携带 Authorization: Bearer token
 */
@Configuration          // 标记为Spring配置类，项目启动自动加载
@EnableWebSecurity      // 开启SpringSecurity Web安全拦截功能
@EnableMethodSecurity   // 开启方法级权限校验（@PreAuthorize注解可用）
public class SecurityConfig {

    // 自定义JWT校验过滤器，解析请求头Token、封装登录用户上下文
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // 构造注入过滤器（Spring自动注入Bean）
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * CORS跨域配置Bean
     * 解决前端Vue(3000端口)访问后端8080端口跨域报错
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        // 允许的前端访问源（本地开发前端地址）
        configuration.setAllowedOriginPatterns(List.of(
                "http://localhost:3000",
                "http://127.0.0.1:3000"
        ));
        // 允许所有请求方式：增删改查+预检OPTIONS
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        // 放行所有请求头（包含Authorization携带token）
        configuration.setAllowedHeaders(List.of("*"));
        // 允许前端携带Cookie/凭证（JWT场景开启兼容）
        configuration.setAllowCredentials(true);
        // 预检请求缓存有效期1小时，减少OPTIONS重复请求
        configuration.setMaxAge(3600L);

        // 全局所有接口应用这套跨域规则
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * SpringSecurity核心安全过滤链
     * 定义：csrf、session、放行接口、认证规则、自定义JWT过滤器顺序
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // 1. 启用上面定义的跨域配置
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // 2. 关闭CSRF防护：JWT无状态架构不需要csrf token
                .csrf(AbstractHttpConfigurer::disable)
                // 3. 关闭表单登录、Basic弹窗登录（前后端分离用JWT，不需要）
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                // 4. 无状态会话策略：完全禁用HttpSession，认证全靠JWT，服务端不存储登录状态
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 5. 接口权限放行规则
                .authorizeHttpRequests(auth -> auth
                        // 放行所有OPTIONS预检请求（跨域必加，否则前端预检被拦截）
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // 无需登录直接放行的接口白名单
                        .requestMatchers(
                                "/auth/login",          // 登录接口（前端POST/api/login）
                                "/auth/register",       // 注册接口
                                "/ws/**",               // WebSocket租房实时消息
                                "/doc.html",            // Knife4j文档首页
                                "/webjars/**",
                                "/v3/api-docs/**",      // OpenAPI3接口文档
                                "/swagger-resources/**",
                                "/file/signed-url/**"   // 文件临时签名地址（无需登录）
                        ).permitAll()
                        // 除白名单以外，所有接口必须携带有效JWT Token登录才能访问
                        .anyRequest().authenticated()
                )
                // 6. 将自定义JWT过滤器放在账号密码认证过滤器之前
                // 流程：请求进来先执行Jwt过滤器解析token，再走Security原有认证逻辑
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        // 构建并返回安全过滤链
        return http.build();
    }
}