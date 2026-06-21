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
 * OCR识别记录服务实现类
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

    @Override
    public IPage<OcrRecordVo> listRecords(OcrQueryDto queryDto) {
        Page<OcrRecord> page = new Page<>(queryDto.getPageNum(), queryDto.getPageSize());
        LambdaQueryWrapper<OcrRecord> wrapper = new LambdaQueryWrapper<>();
        if (queryDto.getUserId() != null) wrapper.eq(OcrRecord::getUserId, queryDto.getUserId());
        wrapper.orderByDesc(OcrRecord::getCreateTime);
        IPage<OcrRecord> recordPage = ocrRecordMapper.selectPage(page, wrapper);
        return recordPage.convert(OcrRecordVo::fromEntity);
    }

    @Override
    public OcrRecordVo getDetail(Long id) {
        OcrRecord record = ocrRecordMapper.selectById(id);
        if (record == null) throw new BusinessException(404, "OCR记录不存在");
        return OcrRecordVo.fromEntity(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OcrRecordVo saveRecord(OcrSaveDto saveDto, Long userId) {
        OcrRecord record = new OcrRecord();
        record.setOriginalImage(saveDto.getOriginalImage());
        record.setRecognizedText(saveDto.getRecognizedText());
        record.setExtractedAddress(saveDto.getExtractedAddress());
        record.setExtractedPhone(saveDto.getExtractedPhone());
        record.setExtractedRent(saveDto.getExtractedRent());
        record.setConfidence(saveDto.getConfidence());
        record.setHouseId(saveDto.getHouseId());
        record.setUserId(userId);
        record.setCreateTime(LocalDateTime.now());
        ocrRecordMapper.insert(record);
        log.info("OCR记录保存成功: recordId={}", record.getId());

        // [需求1] OCR识别完成后，自动提取地址和租金创建房源
        String address = saveDto.getExtractedAddress();
        String rentStr = saveDto.getExtractedRent();
        if (address != null && !address.isEmpty() && rentStr != null && !rentStr.isEmpty()) {
            try {
                HouseInfo house = new HouseInfo();
                house.setTitle(address);
                house.setAddress(address);
                house.setDistrict(extractDistrict(address));
                house.setRent(new BigDecimal(rentStr));
                house.setUserId(userId);
                house.setStatus(1);
                house.setCreateTime(LocalDateTime.now());
                house.setUpdateTime(LocalDateTime.now());
                houseInfoMapper.insert(house);

                record.setHouseId(house.getId());
                ocrRecordMapper.updateById(record);

                log.info("OCR自动创建房源成功: houseId={}, title={}, rent={}", house.getId(), address, rentStr);
            } catch (NumberFormatException e) {
                log.warn("OCR识别租金格式异常，跳过自动创建房源: rentStr={}", rentStr);
            }
        } else {
            log.info("OCR识别地址或租金为空，跳过自动创建房源: address={}, rent={}", address, rentStr);
        }

        return OcrRecordVo.fromEntity(record);
    }

    /**
     * 从地址中提取区域信息
     */
    private String extractDistrict(String address) {
        if (address == null) return null;
        String[] districts = {"朝阳区","海淀区","东城区","西城区","丰台区","石景山区","通州区","大兴区",
                              "浦东新区","黄浦区","徐汇区","静安区","长宁区","杨浦区","虹口区","闵行区",
                              "天河区","越秀区","海珠区","白云区","番禺区","南山区","福田区","罗湖区"};
        for (String d : districts) {
            if (address.contains(d)) return d;
        }
        return address.length() > 20 ? address.substring(0, 20) : address;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long id, Long userId) {
        OcrRecord record = ocrRecordMapper.selectById(id);
        if (record == null) throw new BusinessException(404, "OCR记录不存在");
        if (!record.getUserId().equals(userId)) throw new BusinessException(403, "无权删除");
        ocrRecordMapper.deleteById(id);
        log.info("OCR记录已删除: recordId={}", id);
    }
}
