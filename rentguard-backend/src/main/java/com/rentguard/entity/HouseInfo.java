package com.rentguard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房源信息实体类
 * 对应数据库表 house_info
 */
@Data
@TableName("house_info")
public class HouseInfo {

    /** 房源ID（主键，雪花算法） */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /** 房源标题 */
    private String title;

    /** 详细地址 */
    private String address;

    /** 所属区域（如：朝阳区、海淀区） */
    private String district;

    /** 月租金（元） */
    private BigDecimal rent;

    /** 面积（平方米） */
    private BigDecimal area;

    /** 户型（如：2室1厅1卫） */
    private String houseType;

    /** 楼层信息（如：中层/共18层） */
    private String floorInfo;

    /** 装修情况（如：精装/简装/毛坯） */
    private String decoration;

    /** 朝向（如：朝南/南北通透） */
    private String orientation;

    /** 联系电话 */
    private String contactPhone;

    /** 房源描述（长文本） */
    private String description;

    /** 房源图片URL列表（JSON数组字符串，如：["url1","url2"]） */
    private String images;

    /** 状态：0-已下架，1-已上架 */
    private Integer status;

    /** 发布用户ID */
    private Long userId;

    /** 浏览次数 */
    private Integer viewCount;

    /** 创建时间（自动填充） */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 更新时间（自动填充） */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除：0-未删除，1-已删除 */
    @TableLogic
    private Integer deleted;
}
