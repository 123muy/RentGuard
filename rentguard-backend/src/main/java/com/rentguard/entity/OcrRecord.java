package com.rentguard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OCR识别记录实体类
 * 对应数据库表 ocr_record
 */
@Data
@TableName("ocr_record")
public class OcrRecord {

    /** 记录ID（主键，雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 上传用户ID */
    private Long userId;

    /** 关联房源ID（识别后自动填充时使用） */
    private Long houseId;

    /** 原始图片文件名 */
    private String imageName;

    /** MinIO中图片存储路径 */
    private String imagePath;

    /** 原始图片路径（前端上传的图片URL） */
    private String originalImage;

    /** 完整的识别原始文本 */
    private String recognizedText;

    /** 识别出的地址 */
    private String extractedAddress;

    /** 识别出的电话 */
    private String extractedPhone;

    /** 识别出的租金 */
    private String extractedRent;

    /** 识别结果置信度（0-100） */
    private BigDecimal confidence;

    /** 创建时间（自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 逻辑删除：0-未删除，1-已删除 */
    @TableLogic
    private Integer deleted;
}
