package com.rentguard.websocket;

import cn.hutool.json.JSONUtil;
import com.rentguard.dto.WsNotificationDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket消息推送处理器
 * 用于实现后端向前端实时推送通知、上传进度、房源提醒等实时消息
 * 存储在线用户与WebSocket会话映射，支持单点推送、全局广播两种发送模式
 */
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    /**
     * 在线用户会话缓存
     * key = 登录用户userId
     * value = 当前用户WebSocket长连接会话对象
     * ConcurrentHashMap：线程安全，多用户同时上下线无并发冲突
     */
    private static final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    /**
     * 客户端建立WebSocket连接成功回调
     * @param session 当前客户端会话对象
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        // 从会话属性中取出过滤器提前存入的登录用户ID
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            // 将用户会话存入在线缓存
            userSessions.put(userId, session);
            log.info("WebSocket长连接建立成功，用户ID={}", userId);
        }
    }

    /**
     * 接收前端发来的文本消息（本项目前端只收不发，仅打印日志）
     * @param session 当前会话
     * @param message 前端发送的文本消息
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        log.debug("收到WebSocket前端消息：{}", message.getPayload());
    }

    /**
     * WebSocket连接断开回调（前端关闭页面、超时断开、网络异常）
     * @param session 断开的会话
     * @param status 断开状态码
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        // 获取断开连接的用户ID
        Long userId = (Long) session.getAttributes().get("userId");
        if (userId != null) {
            // 移除在线会话，释放内存
            userSessions.remove(userId);
            log.info("WebSocket连接已断开，用户ID={}", userId);
        }
    }

    /**
     * 单点推送：向指定单个用户推送实时通知
     * @param userId 目标接收用户ID
     * @param notification 通知传输实体（消息类型、内容、标题等）
     */
    public void sendToUser(Long userId, WsNotificationDto notification) {
        // 根据用户ID查询在线会话
        WebSocketSession session = userSessions.get(userId);
        // 判断会话存在且连接处于打开状态
        if (session != null && session.isOpen()) {
            try {
                // 将通知对象转为JSON字符串
                String message = JSONUtil.toJsonStr(notification);
                // 向前端发送文本消息
                session.sendMessage(new TextMessage(message));
                log.debug("单点消息推送成功，用户ID={}, 消息类型={}", userId, notification.getType());
            } catch (IOException e) {
                log.error("单点消息推送失败，用户ID={}，异常信息：{}", userId, e.getMessage());
            }
        }
    }

    /**
     * 全局广播：给所有在线用户推送同一条通知
     * @param notification 广播消息实体
     */
    public void broadcast(WsNotificationDto notification) {
        // 遍历全部在线用户会话
        userSessions.forEach((userId, session) -> {
            if (session.isOpen()) {
                try {
                    // 转JSON并推送
                    session.sendMessage(new TextMessage(JSONUtil.toJsonStr(notification)));
                } catch (IOException e) {
                    log.error("全局广播消息推送失败：{}", e.getMessage());
                }
            }
        });
    }
}