package com.rentguard.vo;

import com.rentguard.entity.HouseInfo;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房源详情VO（含描述和图片）
 */
@Data
public class HouseDetailVo {
    private Long id;
    private String title;
    private String address;
    private String district;
    private BigDecimal rent;
    private BigDecimal area;
    private String houseType;
    private String floorInfo;
    private String decoration;
    private String orientation;
    private String contactPhone;
    private String description;
    private String images;
    private Integer status;
    private Long userId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static HouseDetailVo fromEntity(HouseInfo info) {
        HouseDetailVo vo = new HouseDetailVo();
        vo.setId(info.getId());
        vo.setTitle(info.getTitle());
        vo.setAddress(info.getAddress());
        vo.setDistrict(info.getDistrict());
        vo.setRent(info.getRent());
        vo.setArea(info.getArea());
        vo.setHouseType(info.getHouseType());
        vo.setFloorInfo(info.getFloorInfo());
        vo.setDecoration(info.getDecoration());
        vo.setOrientation(info.getOrientation());
        vo.setContactPhone(info.getContactPhone());
        vo.setDescription(info.getDescription());
        vo.setImages(info.getImages());
        vo.setStatus(info.getStatus());
        vo.setUserId(info.getUserId());
        vo.setCreateTime(info.getCreateTime());
        vo.setUpdateTime(info.getUpdateTime());
        return vo;
    }
}