package com.rentguard.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket 握手拦截器
 * 在 WebSocket 握手时从请求参数中提取用户ID，存入 session 属性
 */
@Component
public class WebSocketHandshakeInterceptor implements HandshakeInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketHandshakeInterceptor.class);

    /**
     * 握手前调用：提取 userId 参数
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        // 从 URL 查询参数中获取 userId
        String query = request.getURI().getQuery();
        if (query != null && query.contains("userId=")) {
            for (String param : query.split("&")) {
                String[] kv = param.split("=");
                if (kv.length == 2 && "userId".equals(kv[0])) {
                    try {
                        attributes.put("userId", Long.parseLong(kv[1]));
                        log.info("WebSocket 握手成功：userId={}", kv[1]);
                    } catch (NumberFormatException e) {
                        log.error("WebSocket 握手失败：userId 格式错误");
                        return false;
                    }
                    return true;
                }
            }
        }
        log.warn("WebSocket 握手失败：未提供 userId 参数");
        return false;
    }

    /**
     * 握手后调用
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 无需处理
    }
}
