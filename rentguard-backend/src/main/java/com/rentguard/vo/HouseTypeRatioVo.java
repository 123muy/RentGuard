package com.rentguard.vo;

import lombok.Data;

/**
 * 户型占比统计VO（用于饼图）
 */
@Data
public class HouseTypeRatioVo {
    private String houseType;
    private Long count;
    private Double percentage;
}