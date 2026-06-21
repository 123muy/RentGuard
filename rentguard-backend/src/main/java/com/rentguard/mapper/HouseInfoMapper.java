package com.rentguard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rentguard.entity.HouseInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 房源信息 Mapper
 * 对应数据库表 house_info
 */
@Mapper
public interface HouseInfoMapper extends BaseMapper<HouseInfo> {
}
