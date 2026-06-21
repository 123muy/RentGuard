package com.rentguard.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 房源查询请求DTO
 * 支持按标题、区域、租金范围、户型、状态等条件分页查询
 */
@Data
public class HouseQueryDto {

    /** 当前页码，默认1 */
    private Integer pageNum = 1;

    /** 每页条数，默认10 */
    private Integer pageSize = 10;

    /** 房源标题关键词 */
    private String keyword;

    /** 区域筛选 */
    private String district;

    /** 租金最小值 */
    private BigDecimal minRent;

    /** 租金最大值 */
    private BigDecimal maxRent;

    /** 户型筛选 */
    private String houseType;

    /** 状态筛选：1-在租，0-已租 */
    private Integer status;

    /** 排序字段，默认create_time */
    private String sortField = "create_time";

    /** 排序方式：asc-升序，desc-降序 */
    private String sortOrder = "desc";
}