package com.rentguard.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;

/**
 * OCR识别结果保存请求DTO
 * 前端Tesseract.js识别完成后，将结果提交到后端保存
 */
@Data
public class OcrSaveDto {

    /** 原始图片MinIO路径 */
    @NotBlank(message = "原始图片路径不能为空")
    private String originalImage;

    /** OCR识别出的文本 */
    @NotBlank(message = "识别文本不能为空")
    private String recognizedText;

    /** AI提取的地址信息 */
    private String extractedAddress;

    /** AI提取的联系电话 */
    private String extractedPhone;

    /** AI提取的月租金 */
    private String extractedRent;

    /** 识别置信度（0-100） */
    private BigDecimal confidence;

    /** 关联房源ID，用于自动填充表单 */
    private Long houseId;
}