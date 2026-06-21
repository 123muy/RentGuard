package com.rentguard.service;

import com.rentguard.dto.WsNotificationDto;
import org.springframework.stereotype.Service;

/**
 * 通知服务
 * 通过 WebSocket 推送实时通知到前端
 */
@Service
public class NotificationService {

    private final com.rentguard.websocket.NotificationWebSocketHandler webSocketHandler;

    public NotificationService(com.rentguard.websocket.NotificationWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    /**
     * 推送文件上传完成通知
     */
    public void notifyFileUploadComplete(Long userId, Long fileId, String fileName) {
        WsNotificationDto dto = new WsNotificationDto();
        dto.setType("file_upload_complete");
        dto.setTitle("文件上传完成");
        dto.setMessage("文件 " + fileName + " 已上传成功");
        dto.setRelatedId(fileId);
        dto.setTimestamp(System.currentTimeMillis());
        webSocketHandler.sendToUser(userId, dto);
    }

    /**
     * 推送房源新增成功通知
     */
    public void notifyHouseAddSuccess(Long userId, Long houseId, String title) {
        WsNotificationDto dto = new WsNotificationDto();
        dto.setType("house_add_success");
        dto.setTitle("房源新增成功");
        dto.setMessage("房源 " + title + " 已添加成功");
        dto.setRelatedId(houseId);
        dto.setTimestamp(System.currentTimeMillis());
        webSocketHandler.sendToUser(userId, dto);
    }

    /**
     * 推送OCR识别完成通知
     */
    public void notifyOcrComplete(Long userId, Long recordId, String address) {
        WsNotificationDto dto = new WsNotificationDto();
        dto.setType("ocr_complete");
        dto.setTitle("OCR识别完成");
        dto.setMessage("图片识别完成" + (address != null ? "：" + address : ""));
        dto.setRelatedId(recordId);
        dto.setTimestamp(System.currentTimeMillis());
        webSocketHandler.sendToUser(userId, dto);
    }
}
