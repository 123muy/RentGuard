package com.rentguard.vo;

import lombok.Data;

/**
 * 趋势统计VO（用于折线图）
 */
@Data
public class TrendVo {
    private String date;
    private Long count;
}