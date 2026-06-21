package com.rentguard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.dto.HouseAddDto;
import com.rentguard.dto.HouseExportVo;
import com.rentguard.dto.HouseQueryDto;
import com.rentguard.dto.HouseUpdateDto;
import com.rentguard.entity.HouseInfo;
import com.rentguard.mapper.HouseInfoMapper;
import com.rentguard.service.HouseInfoService;
import com.rentguard.vo.HouseDetailVo;
import com.rentguard.vo.HouseVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 房源服务实现类
 * 实现房源的完整CRUD功能，支持分页查询、条件筛选、逻辑删除
 */
@Service
public class HouseInfoServiceImpl extends ServiceImpl<HouseInfoMapper, HouseInfo> implements HouseInfoService {

    private static final Logger log = LoggerFactory.getLogger(HouseInfoServiceImpl.class);

    private final HouseInfoMapper houseInfoMapper;

    public HouseInfoServiceImpl(HouseInfoMapper houseInfoMapper) {
        this.houseInfoMapper = houseInfoMapper;
    }

    @Override
    public IPage<HouseVo> listWithCondition(HouseQueryDto queryDto) {
        Page<HouseInfo> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        LambdaQueryWrapper<HouseInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDto.getKeyword())) {
            wrapper.and(w -> w.like(HouseInfo::getTitle, queryDto.getKeyword())
                    .or().like(HouseInfo::getAddress, queryDto.getKeyword()));
        }
        if (StringUtils.hasText(queryDto.getDistrict())) {
            wrapper.eq(HouseInfo::getDistrict, queryDto.getDistrict());
        }
        if (queryDto.getMinRent() != null) {
            wrapper.ge(HouseInfo::getRent, queryDto.getMinRent());
        }
        if (queryDto.getMaxRent() != null) {
            wrapper.le(HouseInfo::getRent, queryDto.getMaxRent());
        }
        if (StringUtils.hasText(queryDto.getHouseType())) {
            wrapper.eq(HouseInfo::getHouseType, queryDto.getHouseType());
        }
        if (queryDto.getStatus() != null) {
            wrapper.eq(HouseInfo::getStatus, queryDto.getStatus());
        }

        if ("asc".equalsIgnoreCase(queryDto.getSortOrder())) {
            wrapper.orderByAsc(HouseInfo::getCreateTime);
        } else {
            wrapper.orderByDesc(HouseInfo::getCreateTime);
        }

        IPage<HouseInfo> infoPage = houseInfoMapper.selectPage(page, wrapper);
        return infoPage.convert(HouseVo::fromEntity);
    }

    @Override
    public HouseDetailVo getDetail(Long id) {
        HouseInfo houseInfo = houseInfoMapper.selectById(id);
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        return HouseDetailVo.fromEntity(houseInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HouseDetailVo addHouse(HouseAddDto addDto, Long userId) {
        HouseInfo houseInfo = new HouseInfo();
        houseInfo.setTitle(addDto.getTitle());
        houseInfo.setAddress(addDto.getAddress());
        houseInfo.setDistrict(addDto.getDistrict());
        houseInfo.setRent(addDto.getRent());
        houseInfo.setArea(addDto.getArea());
        houseInfo.setHouseType(addDto.getHouseType());
        houseInfo.setFloorInfo(addDto.getFloorInfo());
        houseInfo.setDecoration(addDto.getDecoration());
        houseInfo.setOrientation(addDto.getOrientation());
        houseInfo.setContactPhone(addDto.getContactPhone());
        houseInfo.setDescription(addDto.getDescription());
        houseInfo.setImages(addDto.getImages());
        houseInfo.setStatus(addDto.getStatus() != null ? addDto.getStatus() : 1);
        houseInfo.setUserId(userId);
        houseInfo.setCreateTime(LocalDateTime.now());
        houseInfo.setUpdateTime(LocalDateTime.now());
        houseInfoMapper.insert(houseInfo);

        log.info("房源添加成功：houseId={}, title={}", houseInfo.getId(), houseInfo.getTitle());
        return HouseDetailVo.fromEntity(houseInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public HouseDetailVo updateHouse(HouseUpdateDto updateDto, Long userId) {
        HouseInfo houseInfo = houseInfoMapper.selectById(updateDto.getId());
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        if (!houseInfo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权修改他人房源");
        }

        if (updateDto.getTitle() != null) houseInfo.setTitle(updateDto.getTitle());
        if (updateDto.getAddress() != null) houseInfo.setAddress(updateDto.getAddress());
        if (updateDto.getDistrict() != null) houseInfo.setDistrict(updateDto.getDistrict());
        if (updateDto.getRent() != null) houseInfo.setRent(updateDto.getRent());
        if (updateDto.getArea() != null) houseInfo.setArea(updateDto.getArea());
        if (updateDto.getHouseType() != null) houseInfo.setHouseType(updateDto.getHouseType());
        if (updateDto.getFloorInfo() != null) houseInfo.setFloorInfo(updateDto.getFloorInfo());
        if (updateDto.getDecoration() != null) houseInfo.setDecoration(updateDto.getDecoration());
        if (updateDto.getOrientation() != null) houseInfo.setOrientation(updateDto.getOrientation());
        if (updateDto.getContactPhone() != null) houseInfo.setContactPhone(updateDto.getContactPhone());
        if (updateDto.getDescription() != null) houseInfo.setDescription(updateDto.getDescription());
        if (updateDto.getImages() != null) houseInfo.setImages(updateDto.getImages());
        if (updateDto.getStatus() != null) houseInfo.setStatus(updateDto.getStatus());
        houseInfo.setUpdateTime(LocalDateTime.now());
        houseInfoMapper.updateById(houseInfo);

        log.info("房源更新成功：houseId={}", houseInfo.getId());
        return HouseDetailVo.fromEntity(houseInfo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHouse(Long id, Long userId) {
        HouseInfo houseInfo = houseInfoMapper.selectById(id);
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        if (!houseInfo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除他人房源");
        }

        houseInfoMapper.deleteById(id);
        log.info("房源逻辑删除成功：houseId={}", id);
    }

    @Override
    public List<HouseExportVo> exportHouses(HouseQueryDto queryDto) {
        LambdaQueryWrapper<HouseInfo> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(queryDto.getKeyword())) {
            wrapper.and(w -> w.like(HouseInfo::getTitle, queryDto.getKeyword())
                    .or().like(HouseInfo::getAddress, queryDto.getKeyword()));
        }
        if (StringUtils.hasText(queryDto.getDistrict())) {
            wrapper.eq(HouseInfo::getDistrict, queryDto.getDistrict());
        }
        if (queryDto.getMinRent() != null) {
            wrapper.ge(HouseInfo::getRent, queryDto.getMinRent());
        }
        if (queryDto.getMaxRent() != null) {
            wrapper.le(HouseInfo::getRent, queryDto.getMaxRent());
        }
        if (StringUtils.hasText(queryDto.getHouseType())) {
            wrapper.eq(HouseInfo::getHouseType, queryDto.getHouseType());
        }
        if (queryDto.getStatus() != null) {
            wrapper.eq(HouseInfo::getStatus, queryDto.getStatus());
        }
        wrapper.orderByDesc(HouseInfo::getCreateTime);

        List<HouseInfo> houseList = houseInfoMapper.selectList(wrapper);
        return houseList.stream().map(this::toExportVo).collect(Collectors.toList());
    }

    private HouseExportVo toExportVo(HouseInfo houseInfo) {
        HouseExportVo vo = new HouseExportVo();
        vo.setId(houseInfo.getId());
        vo.setTitle(houseInfo.getTitle());
        vo.setAddress(houseInfo.getAddress());
        vo.setDistrict(houseInfo.getDistrict());
        vo.setRent(houseInfo.getRent());
        vo.setArea(houseInfo.getArea());
        vo.setHouseType(houseInfo.getHouseType());
        vo.setFloorInfo(houseInfo.getFloorInfo());
        vo.setDecoration(houseInfo.getDecoration());
        vo.setOrientation(houseInfo.getOrientation());
        vo.setContactPhone(houseInfo.getContactPhone());
        vo.setStatusName(houseInfo.getStatus() == 1 ? "在租" : "已租");
        vo.setCreateTime(houseInfo.getCreateTime() != null ?
                houseInfo.getCreateTime().toString() : "");
        return vo;
    }
}