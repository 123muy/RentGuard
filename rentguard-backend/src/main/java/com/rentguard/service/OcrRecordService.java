package com.rentguard.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rentguard.dto.OcrQueryDto;
import com.rentguard.dto.OcrSaveDto;
import com.rentguard.entity.OcrRecord;
import com.rentguard.vo.OcrRecordVo;

/**
 * OCR识别记录服务接口
 */
public interface OcrRecordService extends IService<OcrRecord> {

    IPage<OcrRecordVo> listRecords(OcrQueryDto queryDto);

    OcrRecordVo getDetail(Long id);

    OcrRecordVo saveRecord(OcrSaveDto saveDto, Long userId);

    void deleteRecord(Long id, Long userId);
}