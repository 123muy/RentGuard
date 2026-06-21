package com.rentguard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rentguard.entity.HouseFile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 房源文件 Mapper
 * 对应数据库表 house_file
 */
@Mapper
public interface HouseFileMapper extends BaseMapper<HouseFile> {
}
