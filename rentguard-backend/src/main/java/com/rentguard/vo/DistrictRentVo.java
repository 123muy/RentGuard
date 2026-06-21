package com.rentguard.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * District rent statistics VO
 */
@Data
public class DistrictRentVo {
    private String district;
    private BigDecimal avgRent;
    private BigDecimal minRent;
    private BigDecimal maxRent;
    @JsonProperty("houseCount")
    private Long count;
}