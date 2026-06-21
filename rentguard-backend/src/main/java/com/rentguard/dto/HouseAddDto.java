package com.rentguard.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 新增房源请求DTO
 * 包含房源标题、地址、租金、面积、户型等信息
 */
@Data
public class HouseAddDto {

    /** 房源标题 */
    @NotBlank(message = "房源标题不能为空")
    @Size(max = 200, message = "标题最长200个字符")
    private String title;

    /** 详细地址 */
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 500, message = "地址最长500个字符")
    private String address;

    /** 所属区域 */
    @Size(max = 100, message = "区域最长100个字符")
    private String district;

    /** 月租金，必须大于0 */
    @NotNull(message = "月租金不能为空")
    @DecimalMin(value = "0.01", message = "月租金必须大于0")
    private BigDecimal rent;

    /** 面积（平方米），必须大于0 */
    @DecimalMin(value = "0.01", message = "面积必须大于0")
    private BigDecimal area;

    /** 户型，如"两室一厅" */
    @Size(max = 50, message = "户型最长50个字符")
    private String houseType;

    /** 楼层信息，如"中层/共18层" */
    @Size(max = 50, message = "楼层信息最长50个字符")
    private String floorInfo;

    /** 装修情况，如"精装"、"简装"、"毛坯" */
    @Size(max = 50, message = "装修信息最长50个字符")
    private String decoration;

    /** 朝向，如"南北通透" */
    @Size(max = 50, message = "朝向最长50个字符")
    private String orientation;

    /** 联系电话 */
    @Size(max = 20, message = "联系电话最长20个字符")
    private String contactPhone;

    /** 房源描述（富文本） */
    private String description;

    /** 房源图片URL列表，JSON数组格式 */
    private String images;

    /** 状态：1-在租，0-已租 */
    private Integer status = 1;
}