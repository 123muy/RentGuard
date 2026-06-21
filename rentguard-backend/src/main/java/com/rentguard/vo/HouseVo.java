package com.rentguard.vo;

import com.rentguard.entity.HouseInfo;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 房源列表VO
 */
@Data
public class HouseVo {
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
    private Integer status;
    private String contactPhone;
    private Integer viewCount;
    private Integer fileCount;
    private LocalDateTime createTime;

    public static HouseVo fromEntity(HouseInfo info) {
        HouseVo vo = new HouseVo();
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
        vo.setStatus(info.getStatus());
        vo.setContactPhone(info.getContactPhone());
        vo.setViewCount(info.getViewCount());
        vo.setCreateTime(info.getCreateTime());
        return vo;
    }
}
