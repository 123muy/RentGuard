package com.rentguard.vo;

import com.rentguard.entity.OcrRecord;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OCR识别记录VO
 */
@Data
public class OcrRecordVo {
    private Long id;
    private String originalImage;
    private String recognizedText;
    private String extractedAddress;
    private String extractedPhone;
    private String extractedRent;
    private BigDecimal confidence;
    private Long houseId;
    private Long userId;
    private LocalDateTime createTime;

    public static OcrRecordVo fromEntity(OcrRecord record) {
        OcrRecordVo vo = new OcrRecordVo();
        vo.setId(record.getId());
        vo.setOriginalImage(record.getOriginalImage());
        vo.setRecognizedText(record.getRecognizedText());
        vo.setExtractedAddress(record.getExtractedAddress());
        vo.setExtractedPhone(record.getExtractedPhone());
        vo.setExtractedRent(record.getExtractedRent());
        vo.setConfidence(record.getConfidence());
        vo.setHouseId(record.getHouseId());
        vo.setUserId(record.getUserId());
        vo.setCreateTime(record.getCreateTime());
        return vo;
    }
}