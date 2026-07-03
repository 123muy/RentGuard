package com.rentguard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.common.exception.BusinessException;
import com.rentguard.dto.OcrQueryDto;
import com.rentguard.dto.OcrSaveDto;
import com.rentguard.entity.HouseInfo;
import com.rentguard.entity.OcrRecord;
import com.rentguard.mapper.HouseInfoMapper;
import com.rentguard.mapper.OcrRecordMapper;
import com.rentguard.service.OcrRecordService;
import com.rentguard.vo.OcrRecordVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * OCR识别记录业务实现类 OcrRecordServiceImpl
 * 实现 OcrRecordService 接口，处理图片文字识别记录全套业务：
 * 1. 分页查询用户自己的OCR识别记录
 * 2. 查询单条识别详情
 * 3. 保存OCR识别结果，并自动根据识别出的地址、租金新建房源
 * 4. 删除本人的OCR识别记录，做归属权限校验
 * 关联两张表：ocr_record（识别记录主表）、house_info（自动生成房源表）
 */
@Service
public class OcrRecordServiceImpl extends ServiceImpl<OcrRecordMapper, OcrRecord> implements OcrRecordService {
    private static final Logger log = LoggerFactory.getLogger(OcrRecordServiceImpl.class);

    private final OcrRecordMapper ocrRecordMapper;
    private final HouseInfoMapper houseInfoMapper;

    public OcrRecordServiceImpl(OcrRecordMapper ocrRecordMapper, HouseInfoMapper houseInfoMapper) {
        this.ocrRecordMapper = ocrRecordMapper;
        this.houseInfoMapper = houseInfoMapper;
    }

    /**
     * 分页查询OCR识别记录
     * @param queryDto 分页条件：页码、每页条数、当前登录用户ID
     * @return 分页OcrRecordVo识别记录列表
     */
    @Override
    public IPage<OcrRecordVo> listRecords(OcrQueryDto queryDto) {
        // 构建分页对象，接收前端分页参数
        Page<OcrRecord> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        LambdaQueryWrapper<OcrRecord> wrapper = new LambdaQueryWrapper<>();

        if (queryDto.getUserId() != null) wrapper.eq(OcrRecord::getUserId, queryDto.getUserId());
        wrapper.orderByDesc(OcrRecord::getCreateTime);

        IPage<OcrRecord> recordPage = ocrRecordMapper.selectPage(page, wrapper);
        return recordPage.convert(OcrRecordVo::fromEntity);
    }

    /**
     * 根据ID查询单条OCR识别完整详情
     * @param id OCR记录主键ID
     * @return OcrRecordVo 完整识别信息（原图、识别文本、提取的地址/电话/租金、置信度）
     */
    @Override
    public OcrRecordVo getDetail(Long id) {
        OcrRecord record = ocrRecordMapper.selectById(id);
        // 记录不存在抛出404业务异常
        if (record == null) throw new BusinessException(404, "OCR记录不存在");
        return OcrRecordVo.fromEntity(record);
    }

    /**
     * 保存OCR识别记录，核心附加逻辑：识别出地址+租金后自动新建房源
     * @Transactional 整体事务：保存记录、新建房源、更新记录关联houseId全部同事务
     * @param saveDto 前端OCR识别结果入参（原图、识别文本、提取字段、置信度）
     * @param userId 当前登录用户ID，标记识别记录归属、自动生成房源归属
     * @return 保存后的OCR记录VO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public OcrRecordVo saveRecord(OcrSaveDto saveDto, Long userId) {
        // 1. 封装OCR识别记录实体，存入数据库
        OcrRecord record = new OcrRecord();
        record.setOriginalImage(saveDto.getOriginalImage());    // 原图文件地址
        record.setRecognizedText(saveDto.getRecognizedText());
        record.setExtractedAddress(saveDto.getExtractedAddress());
        record.setExtractedPhone(saveDto.getExtractedPhone());
        record.setExtractedRent(saveDto.getExtractedRent());
        record.setConfidence(saveDto.getConfidence());          // OCR识别置信度
        record.setHouseId(saveDto.getHouseId());                // 前端手动绑定的房源ID（可为空）
        record.setUserId(userId);
        record.setCreateTime(LocalDateTime.now());
        ocrRecordMapper.insert(record);
        log.info("OCR记录保存成功: recordId={}", record.getId());

        // ========== 业务需求：识别到有效地址+租金，自动创建房源 ==========
        String address = saveDto.getExtractedAddress();
        String rentStr = saveDto.getExtractedRent();
        // 地址、租金都不为空才执行自动建房源逻辑
        if (address != null && !address.isEmpty() && rentStr != null && !rentStr.isEmpty()) {
            try {
                // 封装自动生成的房源实体
                HouseInfo house = new HouseInfo();
                house.setTitle(address);                            // 房源标题默认使用识别地址
                house.setAddress(address);                          // 房源完整地址
                house.setDistrict(extractDistrict(address));         // 从地址中提取行政区
                house.setRent(new BigDecimal(rentStr));             // 租金字符串转数字存入
                house.setUserId(userId);                            // 房源归属当前操作用户
                house.setStatus(1);                                 // 默认状态：1=在租
                house.setCreateTime(LocalDateTime.now());
                house.setUpdateTime(LocalDateTime.now());
                // 插入房源表
                houseInfoMapper.insert(house);

                // 将新建房源ID回填到OCR识别记录，建立关联关系
                record.setHouseId(house.getId());
                ocrRecordMapper.updateById(record);

                log.info("OCR自动创建房源成功: houseId={}, title={}, rent={}", house.getId(), address, rentStr);
            } catch (NumberFormatException e) {
                // 租金字符串无法转为数字时，捕获异常，仅打印警告，不中断整体流程
                log.warn("OCR识别租金格式异常，跳过自动创建房源: rentStr={}", rentStr);
            }
        } else {
            // 地址/租金任一为空，不自动生成房源
            log.info("OCR识别地址或租金为空，跳过自动创建房源: address={}, rent={}", address, rentStr);
        }

        return OcrRecordVo.fromEntity(record);
    }

    /**
     * 私有工具方法：从完整地址字符串中匹配提取行政区
     * 内置全国主流城市区县白名单，匹配到直接返回；无匹配截取前20字符作为区域兜底
     * @param address OCR识别出的完整房源地址
     * @return 提取后的区域名称
     */
    private String extractDistrict(String address) {
        if (address == null) return null;
        // 预置北上广深主流区县列表
        String[] districts = {"朝阳区","海淀区","东城区","西城区","丰台区","石景山区","通州区","大兴区",
                "浦东新区","黄浦区","徐汇区","静安区","长宁区","杨浦区","虹口区","闵行区",
                "天河区","越秀区","海珠区","白云区","番禺区","南山区","福田区","罗湖区"};
        // 循环匹配区县关键词
        for (String d : districts) {
            if (address.contains(d)) return d;
        }
        // 未匹配到区县：地址超过20位截取前20，否则返回完整地址作为区域兜底
        return address.length() > 20 ? address.substring(0, 20) : address;
    }

    /**
     * 删除OCR识别记录，带归属人权限校验
     * @Transactional 删除异常自动回滚
     * @param id OCR记录ID
     * @param userId 当前登录用户ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long id, Long userId) {
        OcrRecord record = ocrRecordMapper.selectById(id);
        if (record == null) throw new BusinessException(404, "OCR记录不存在");
        // 权限校验：仅识别记录创建人可删除，他人禁止操作
        if (!record.getUserId().equals(userId)) throw new BusinessException(403, "无权删除");
        // 物理删除OCR记录
        ocrRecordMapper.deleteById(id);
        log.info("OCR记录已删除: recordId={}", id);
    }
}