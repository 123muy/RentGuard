package com.rentguard.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rentguard.dto.HouseAddDto;
import com.rentguard.dto.HouseExportVo;
import com.rentguard.dto.HouseQueryDto;
import com.rentguard.dto.HouseUpdateDto;
import com.rentguard.entity.HouseInfo;
import com.rentguard.vo.HouseDetailVo;
import com.rentguard.vo.HouseVo;

import java.util.List;

/**
 * 房源服务接口
 * 定义房源管理相关的业务逻辑契约
 */
public interface HouseInfoService extends IService<HouseInfo> {

    /**
     * 分页条件查询房源列表
     */
    IPage<HouseVo> listWithCondition(HouseQueryDto queryDto);

    /**
     * 查看房源详情（同时增加浏览次数）
     */
    HouseDetailVo getDetail(Long id);

    /**
     * 新增房源
     */
    HouseDetailVo addHouse(HouseAddDto addDto, Long userId);

    /**
     * 编辑房源（仅允许房源发布者修改）
     */
    HouseDetailVo updateHouse(HouseUpdateDto updateDto, Long userId);

    /**
     * 逻辑删除房源（仅允许房源发布者删除）
     */
    void deleteHouse(Long id, Long userId);

    /**
     * 导出房源列表（不限制分页，返回全部匹配数据）
     *
     * @param queryDto 查询条件（不含分页）
     * @return 房源导出数据列表
     */
    List<HouseExportVo> exportHouses(HouseQueryDto queryDto);
}
