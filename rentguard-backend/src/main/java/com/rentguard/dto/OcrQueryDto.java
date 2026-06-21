package com.rentguard.dto;

import lombok.Data;

/**
 * OCR记录查询请求DTO
 */
@Data
public class OcrQueryDto {

    /** 当前页码，默认1 */
    private Integer pageNum = 1;

    /** 每页条数，默认10 */
    private Integer pageSize = 10;

    /** 用户ID，查看指定用户的OCR记录 */
    private Long userId;
}