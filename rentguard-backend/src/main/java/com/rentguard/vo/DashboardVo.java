package com.rentguard.vo;

import lombok.Data;

/**
 * 首页Dashboard统计VO
 */
@Data
public class DashboardVo {
    private Long houseCount;
    private Long noteCount;
    private Long fileCount;
    private Long ocrCount;
    private Long userCount;
    private Long todayHouseCount;
}