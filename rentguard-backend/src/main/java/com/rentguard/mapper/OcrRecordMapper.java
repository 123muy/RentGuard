package com.rentguard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rentguard.entity.OcrRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * OCR记录 Mapper
 * 对应数据库表 ocr_record
 */
@Mapper
public interface OcrRecordMapper extends BaseMapper<OcrRecord> {
}
