package com.rentguard.filter;

import com.rentguard.common.utils.JwtUtil;
import com.rentguard.config.JwtConfig;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * JWT登录认证全局过滤器
 * 继承OncePerRequestFilter：保证每个请求只执行1次过滤逻辑
 * 执行顺序：放在SpringSecurity用户名密码过滤器之前
 * 核心职责：
 * 1. 从请求头提取Bearer格式JWT令牌
 * 2. 解析、校验Token是否合法、是否过期
 * 3. 校验通过后，构建登录认证对象存入Security全局上下文，标识用户已登录
 * 4. 自动判断是否接近过期，刷新Token并通过响应头返回给前端
 * 5. 无Token/Token非法时清空登录上下文，交由全局异常返回401未登录
 */
@Component // 交给Spring IoC容器自动管理，自动注入依赖
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    // 日志对象，完整记录鉴权全流程，线上排查登录失效、Token异常问题
    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    // JWT工具类：负责解析、校验、刷新Token
    private final JwtUtil jwtUtil;
    // JWT配置类：读取yml配置的Header名称、Bearer前缀、过期阈值
    private final JwtConfig jwtConfig;

    // 构造函数注入依赖（Spring推荐构造注入）
    public JwtAuthenticationFilter(JwtUtil jwtUtil, JwtConfig jwtConfig) {
        this.jwtUtil = jwtUtil;
        this.jwtConfig = jwtConfig;
    }

    /**
     * 过滤器核心处理方法，所有HTTP请求都会进入该方法执行鉴权逻辑
     * @param request 前端请求对象
     * @param response 后端响应对象
     * @param filterChain 过滤器链，放行后执行下一个过滤器/Controller接口
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. 调用工具方法，剥离Bearer前缀，获取纯净JWT字符串
        String token = extractToken(request);
        // 获取当前请求接口路径
        String requestUri = request.getRequestURI();
        log.info("[JWT-FILTER] 请求地址: {}, 是否携带Token: {}", requestUri, StringUtils.hasText(token));

        // 仅当请求携带有效Token时，执行解析、鉴权、续期逻辑
        if (StringUtils.hasText(token)) {
            try {
                // 2. 解析Token，取出存储的用户ID、用户名
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);
                log.info("[JWT-FILTER] Token解析成功, 用户ID={}, 用户名={}", userId, username);

                // 3. 全量校验Token：签名、格式、是否过期、算法合法性
                boolean valid = jwtUtil.validateToken(token);
                log.info("[JWT-FILTER] Token校验结果: {}", valid);

                // 用户ID不为空 + Token校验合法 → 构建登录凭证存入SpringSecurity上下文
                if (userId != null && valid) {
                    // 构造认证对象：主体为用户ID，凭证null，权限集合为空（本项目仅靠userId鉴权，无角色权限）
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                    // 存入全局安全上下文，Spring识别当前请求为已登录状态
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("[JWT-FILTER] 已设置登录上下文, 用户ID={}", userId);

                    // 4. 自动续期判断：剩余时长低于刷新阈值则生成新Token
                    if (jwtUtil.shouldRefresh(token)) {
                        String newToken = jwtUtil.refreshToken(token);
                        if (newToken != null) {
                            // 将新Token写入响应头，前端拦截Header替换本地存储的旧Token
                            response.setHeader(jwtConfig.getHeader(),
                                    jwtConfig.getTokenPrefix() + newToken);
                            log.info("[JWT-FILTER] Token自动刷新完成, 用户ID={}", userId);
                        }
                    }
                } else {
                    // 用户ID为空 或 Token校验失败，不生成登录上下文
                    log.warn("[JWT-FILTER] 无法设置登录上下文: userId={}, token合法={}", userId, valid);
                }
            } catch (Exception e) {
                // 捕获所有Token异常：签名篡改、过期、格式错误、解析失败
                log.error("[JWT-FILTER] Token处理发生异常: {}", e.getMessage(), e);
                // 清空安全上下文，标记当前请求未登录
                SecurityContextHolder.clearContext();
            }
        } else {
            // 请求头无Token（登录、注册等白名单接口走这里）
            log.info("[JWT-FILTER] 当前请求无Token, 地址: {}", requestUri);
        }

        // 放行请求，进入后续过滤器链，最终到达Controller业务接口
        filterChain.doFilter(request, response);
    }

    /**
     * 私有工具：从请求头中提取纯净Token字符串
     * 自动打印全部请求头，用于调试前端Header传递、跨域丢失、前缀格式错误问题
     * @param request 请求对象
     * @return 去除Bearer前缀的纯Token，格式错误/无Header返回null
     */
    private String extractToken(HttpServletRequest request) {
        // 遍历打印所有请求头，方便定位前端传参问题
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        StringBuilder sb = new StringBuilder();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            String value = request.getHeader(name);
            sb.append(name).append("=");
            // 超长Token截断打印，避免日志内容过长刷屏
            if (value != null && value.length() > 80) {
                sb.append(value.substring(0, 80)).append("...");
            } else {
                sb.append(value);
            }
            sb.append(" | ");
        }
        log.info("[JWT-FILTER] 全部请求头: {}", sb.toString());
        // 打印配置文件定义的Header名称、Bearer前缀，核对前后端配置是否统一
        log.info("[JWT-FILTER] 配置读取的鉴权Header名称: '{}'", jwtConfig.getHeader());
        log.info("[JWT-FILTER] 配置读取的Token前缀: '{}'", jwtConfig.getTokenPrefix());

        // 读取Authorization原始头值
        String bearerToken = request.getHeader(jwtConfig.getHeader());
        log.info("[JWT-FILTER] Header原始内容: {}", bearerToken);

        // 判断Header存在，并且以 Bearer 空格前缀开头（标准JWT传输格式）
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(jwtConfig.getTokenPrefix())) {
            // 截取前缀后的纯Token字符串返回
            String token = bearerToken.substring(jwtConfig.getTokenPrefix().length());
            log.info("[JWT-FILTER] 提取到有效Token, 字符长度={}", token.length());
            return token;
        }
        // 存在Header但前缀格式不匹配，打印警告日志提示前端格式错误
        if (StringUtils.hasText(bearerToken)) {
            log.warn("[JWT-FILTER] Authorization头存在但格式错误, 开头片段: {}",
                    bearerToken.substring(0, Math.min(30, bearerToken.length())));
        }
        // 无合法Token，返回null
        return null;
    }
}