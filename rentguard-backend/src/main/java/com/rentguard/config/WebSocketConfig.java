package com.rentguard.config;

import com.rentguard.websocket.NotificationWebSocketHandler;
import com.rentguard.websocket.WebSocketHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket全局配置类
 * 开启Spring WebSocket功能，注册消息推送的长连接接口地址
 * 绑定握手拦截器，握手时解析用户ID，同时放行跨域连接
 */
@Configuration
@EnableWebSocket // 开启Spring WebSocket支持，必须加该注解才会生效
public class WebSocketConfig implements WebSocketConfigurer {

    // 注入消息处理器：处理连接、收发消息、单点/广播推送
    private final NotificationWebSocketHandler notificationHandler;
    // 注入握手拦截器：建立连接前解析url里的userId，校验身份
    private final WebSocketHandshakeInterceptor handshakeInterceptor;

    // 构造注入两个WebSocket组件
    public WebSocketConfig(NotificationWebSocketHandler notificationHandler,
                           WebSocketHandshakeInterceptor handshakeInterceptor) {
        this.notificationHandler = notificationHandler;
        this.handshakeInterceptor = handshakeInterceptor;
    }

    /**
     * 注册WebSocket端点、绑定拦截器、配置跨域
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry
                // 绑定消息处理器，指定前端连接地址：ws://域名/ws/notification
                .addHandler(notificationHandler, "/ws/notification")
                // 绑定握手拦截器，建立连接前执行拦截逻辑（提取userId）
                .addInterceptors(handshakeInterceptor)
                // 允许所有前端域名跨域建立ws连接
                .setAllowedOrigins("*");
    }
}