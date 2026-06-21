package com.rentguard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * WebSocket通知消息DTO
 * 用于实时推送各类系统通知到前端
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WsNotificationDto {

    /** 通知类型：ocr_complete, upload_complete, house_added */
    private String type;

    /** 通知标题 */
    private String title;

    /** 通知内容 */
    private String message;

    /** 关联数据ID（房源ID/文件ID/OCR记录ID） */
    private Long relatedId;

    /** 通知时间戳 */
    private Long timestamp;
}