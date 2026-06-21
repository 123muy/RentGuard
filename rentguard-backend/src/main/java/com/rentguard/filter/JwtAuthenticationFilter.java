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
 * JWT 认证过滤器
 * 从请求头提取 Token、校验并设置 Spring Security 认证上下文
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtUtil jwtUtil;
    private final JwtConfig jwtConfig;

    public JwtAuthenticationFilter(JwtUtil jwtUtil, JwtConfig jwtConfig) {
        this.jwtUtil = jwtUtil;
        this.jwtConfig = jwtConfig;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String token = extractToken(request);
        String requestUri = request.getRequestURI();
        log.info("[JWT-FILTER] Request URI: {}, hasToken: {}", requestUri, StringUtils.hasText(token));

        if (StringUtils.hasText(token)) {
            try {
                Long userId = jwtUtil.getUserIdFromToken(token);
                String username = jwtUtil.getUsernameFromToken(token);

                log.info("[JWT-FILTER] Token parsed: userId={}, username={}", userId, username);

                boolean valid = jwtUtil.validateToken(token);
                log.info("[JWT-FILTER] Token valid: {}", valid);

                if (userId != null && valid) {
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(userId, null, Collections.emptyList());
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.info("[JWT-FILTER] Authentication set for userId={}", userId);

                    // Token refresh if needed
                    if (jwtUtil.shouldRefresh(token)) {
                        String newToken = jwtUtil.refreshToken(token);
                        if (newToken != null) {
                            response.setHeader(jwtConfig.getHeader(),
                                    jwtConfig.getTokenPrefix() + newToken);
                            log.info("[JWT-FILTER] Token refreshed for userId={}", userId);
                        }
                    }
                } else {
                    log.warn("[JWT-FILTER] Auth NOT set: userId={}, valid={}", userId, valid);
                }
            } catch (Exception e) {
                log.error("[JWT-FILTER] Exception during token processing: {}", e.getMessage(), e);
                SecurityContextHolder.clearContext();
            }
        } else {
            log.info("[JWT-FILTER] No token in request for URI: {}", requestUri);
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        // Dump all request headers for diagnosis
        java.util.Enumeration<String> headerNames = request.getHeaderNames();
        StringBuilder sb = new StringBuilder();
        while (headerNames.hasMoreElements()) {
            String name = headerNames.nextElement();
            String value = request.getHeader(name);
            sb.append(name).append("=");
            if (value != null && value.length() > 80) {
                sb.append(value.substring(0, 80)).append("...");
            } else {
                sb.append(value);
            }
            sb.append(" | ");
        }
        log.info("[JWT-FILTER] All request headers: {}", sb.toString());
        log.info("[JWT-FILTER] Looking for header named: '{}'", jwtConfig.getHeader());
        log.info("[JWT-FILTER] Looking for prefix: '{}'", jwtConfig.getTokenPrefix());
        
        String bearerToken = request.getHeader(jwtConfig.getHeader());
        log.info("[JWT-FILTER] Raw header value: {}", bearerToken);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(jwtConfig.getTokenPrefix())) {
            String token = bearerToken.substring(jwtConfig.getTokenPrefix().length());
            log.info("[JWT-FILTER] Token extracted, length={}", token.length());
            return token;
        }
        if (StringUtils.hasText(bearerToken)) {
            log.warn("[JWT-FILTER] Authorization header present but wrong format, starts with: {}", 
                    bearerToken.substring(0, Math.min(30, bearerToken.length())));
        }
        return null;
    }
}