package com.rentguard.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.rentguard.entity.OperationLogEntity;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志 Mapper 接口
 * ✅ 修复：泛型 OperationLog → OperationLogEntity
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLogEntity> {
}
