package com.rentguard.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 编辑房源请求DTO
 * 仅需传需要修改的字段，房源ID必填
 */
@Data
public class HouseUpdateDto {

    /** 房源ID */
    @NotNull(message = "房源ID不能为空")
    private Long id;

    /** 房源标题 */
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    /** 详细地址 */
    @Size(max = 500, message = "地址最长500个字符")
    private String address;

    /** 所属区域 */
    @Size(max = 100, message = "区域最长100个字符")
    private String district;

    /** 月租金 */
    @DecimalMin(value = "0.01", message = "月租金必须大于0")
    private BigDecimal rent;

    /** 面积 */
    @DecimalMin(value = "0.01", message = "面积必须大于0")
    private BigDecimal area;

    /** 户型 */
    @Size(max = 50, message = "户型最长50个字符")
    private String houseType;

    /** 楼层信息 */
    @Size(max = 50, message = "楼层信息最长50个字符")
    private String floorInfo;

    /** 装修情况 */
    @Size(max = 50, message = "装修信息最长50个字符")
    private String decoration;

    /** 朝向 */
    @Size(max = 50, message = "朝向最长50个字符")
    private String orientation;

    /** 联系电话 */
    @Size(max = 20, message = "联系电话最长20个字符")
    private String contactPhone;

    /** 房源描述 */
    private String description;

    /** 房源图片URL列表 */
    private String images;

    /** 状态 */
    private Integer status;
}