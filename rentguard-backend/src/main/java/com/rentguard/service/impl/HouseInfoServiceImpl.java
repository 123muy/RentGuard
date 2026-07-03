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
 * 房源业务实现类 HouseInfoServiceImpl
 * 实现 HouseInfoService 接口，管理房源全生命周期业务：
 * 1. 多条件分页筛选房源列表
 * 2. 查询单条房源详情
 * 3. 新增房源、修改房源、删除房源（带归属人权限校验）
 * 4. 批量导出房源Excel数据
 * 依赖MyBatis-Plus简化CRUD，添加事务保证数据一致性，控制操作权限
 */
@Service
public class HouseInfoServiceImpl extends ServiceImpl<HouseInfoMapper, HouseInfo> implements HouseInfoService {

    private static final Logger log = LoggerFactory.getLogger(HouseInfoServiceImpl.class);

    private final HouseInfoMapper houseInfoMapper;

    // 构造注入Mapper（Spring推荐注入方式，无循环依赖风险）
    public HouseInfoServiceImpl(HouseInfoMapper houseInfoMapper) {
        this.houseInfoMapper = houseInfoMapper;
    }

    /**
     * 多条件分页查询房源列表
     * @param queryDto 前端分页+筛选条件入参DTO（页码、每页条数、关键词、区域、租金区间、户型、状态、排序）
     * @return 分页包装的HouseVo列表（简化版房源信息，用于前端列表展示）
     */
    @Override
    public IPage<HouseVo> listWithCondition(HouseQueryDto queryDto) {
        // 构建分页对象：当前页、每页条数
        Page<HouseInfo> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        // MyBatis-Plus Lambda安全条件构造器，防止硬编码字段名出错
        LambdaQueryWrapper<HouseInfo> wrapper = new LambdaQueryWrapper<>();

        // 关键词模糊搜索：标题 or 地址包含关键词
        if (StringUtils.hasText(queryDto.getKeyword())) {
            wrapper.and(w -> w.like(HouseInfo::getTitle, queryDto.getKeyword())
                    .or().like(HouseInfo::getAddress, queryDto.getKeyword()));
        }
        // 区域精确匹配
        if (StringUtils.hasText(queryDto.getDistrict())) {
            wrapper.eq(HouseInfo::getDistrict, queryDto.getDistrict());
        }
        // 最低租金 >= 筛选值
        if (queryDto.getMinRent() != null) {
            wrapper.ge(HouseInfo::getRent, queryDto.getMinRent());
        }
        // 最高租金 <= 筛选值
        if (queryDto.getMaxRent() != null) {
            wrapper.le(HouseInfo::getRent, queryDto.getMaxRent());
        }
        // 房屋户型精确匹配
        if (StringUtils.hasText(queryDto.getHouseType())) {
            wrapper.eq(HouseInfo::getHouseType, queryDto.getHouseType());
        }
        // 出租状态筛选（1=在租，0=已租）
        if (queryDto.getStatus() != null) {
            wrapper.eq(HouseInfo::getStatus, queryDto.getStatus());
        }

        // 排序规则：asc升序 / 默认按创建时间倒序（新房源在前）
        if ("asc".equalsIgnoreCase(queryDto.getSortOrder())) {
            wrapper.orderByAsc(HouseInfo::getCreateTime);
        } else {
            wrapper.orderByDesc(HouseInfo::getCreateTime);
        }

        // 执行分页查询数据库
        IPage<HouseInfo> infoPage = houseInfoMapper.selectPage(page, wrapper);
        // 实体HouseInfo批量转换为前端列表VO HouseVo，简化冗余字段
        return infoPage.convert(HouseVo::fromEntity);
    }

    /**
     * 根据房源ID查询房源完整详情
     * @param id 房源主键ID
     * @return HouseDetailVo 完整房源详情VO（用于详情页展示）
     */
    @Override
    public HouseDetailVo getDetail(Long id) {
        // 根据ID查询房源记录
        HouseInfo houseInfo = houseInfoMapper.selectById(id);
        // 不存在抛出404业务异常
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        // 实体转为详情VO返回前端
        return HouseDetailVo.fromEntity(houseInfo);
    }

    /**
     * 新增房源
     * @Transactional：任意异常全部回滚，保证插入原子性
     * @param addDto 前端新增房源入参DTO
     * @param userId 当前登录房东用户ID，标记房源归属人
     * @return 新增完成后的房源详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HouseDetailVo addHouse(HouseAddDto addDto, Long userId) {
        HouseInfo houseInfo = new HouseInfo();
        // 从前端DTO赋值到数据库实体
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
        // 状态不传默认设为1（在租）
        houseInfo.setStatus(addDto.getStatus() != null ? addDto.getStatus() : 1);
        // 绑定房源所属房东ID
        houseInfo.setUserId(userId);
        // 手动填充创建、更新时间（也可交给MyMetaObjectHandler自动填充）
        houseInfo.setCreateTime(LocalDateTime.now());
        houseInfo.setUpdateTime(LocalDateTime.now());
        // 插入数据库
        houseInfoMapper.insert(houseInfo);

        log.info("房源添加成功：houseId={}, title={}", houseInfo.getId(), houseInfo.getTitle());
        return HouseDetailVo.fromEntity(houseInfo);
    }

    /**
     * 修改房源信息，带归属权限校验
     * @Transactional：修改出错回滚
     * @param updateDto 前端修改房源入参DTO
     * @param userId 当前登录用户ID
     * @return 修改后的完整房源详情VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public HouseDetailVo updateHouse(HouseUpdateDto updateDto, Long userId) {
        // 根据ID查询原有房源
        HouseInfo houseInfo = houseInfoMapper.selectById(updateDto.getId());
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        // 权限校验：仅房源创建房东可修改，非本人抛出403无权限
        if (!houseInfo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权修改他人房源");
        }

        // 非空字段才更新，避免前端不传值覆盖原有数据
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
        // 更新操作刷新更新时间
        houseInfo.setUpdateTime(LocalDateTime.now());
        // 执行数据库更新
        houseInfoMapper.updateById(houseInfo);

        log.info("房源更新成功：houseId={}", houseInfo.getId());
        return HouseDetailVo.fromEntity(houseInfo);
    }

    /**
     * 删除房源，归属人权限校验
     * @Transactional：删除失败回滚
     * @param id 房源ID
     * @param userId 当前登录用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHouse(Long id, Long userId) {
        HouseInfo houseInfo = houseInfoMapper.selectById(id);
        if (houseInfo == null) {
            throw new BusinessException(404, "房源不存在");
        }
        // 仅房源创建人可删除
        if (!houseInfo.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权删除他人房源");
        }

        // 物理删除（如需逻辑删除改用update设置is_deleted=1）
        houseInfoMapper.deleteById(id);
        log.info("房源删除成功：houseId={}", id);
    }

    /**
     * 导出房源列表数据（用于Excel导出）
     * @param queryDto 和分页查询相同的筛选条件
     * @return 批量导出专用VO集合，字段适配Excel表头
     */
    @Override
    public List<HouseExportVo> exportHouses(HouseQueryDto queryDto) {
        LambdaQueryWrapper<HouseInfo> wrapper = new LambdaQueryWrapper<>();

        // 筛选条件和分页列表完全一致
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
        // 导出按创建时间倒序
        wrapper.orderByDesc(HouseInfo::getCreateTime);

        // 查询全部符合条件的数据（不分页）
        List<HouseInfo> houseList = houseInfoMapper.selectList(wrapper);
        // Stream流批量转为导出专用VO
        return houseList.stream().map(this::toExportVo).collect(Collectors.toList());
    }

    /**
     * 私有工具转换方法：数据库实体HouseInfo → Excel导出HouseExportVo
     * 做数据格式化：数字状态转中文、时间转字符串
     */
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
        // 数字状态转中文文本，Excel可读性更好
        vo.setStatusName(houseInfo.getStatus() == 1 ? "在租" : "已租");
        // LocalDateTime转字符串，适配Excel导出
        vo.setCreateTime(houseInfo.getCreateTime() != null ?
                houseInfo.getCreateTime().toString() : "");
        return vo;
    }
}