package com.rentguard.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.rentguard.entity.OperationLogEntity;
import com.rentguard.mapper.OperationLogMapper;
import com.rentguard.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 操作日志服务实现类
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity>
        implements OperationLogService {

    private static final Logger log = LoggerFactory.getLogger(OperationLogServiceImpl.class);

    @Override
    public IPage<OperationLogEntity> listLogs(Integer pageNum, Integer pageSize, String operation) {
        log.debug("操作日志查询：pageNum={}, pageSize={}, operation={}", pageNum, pageSize, operation);

        Page<OperationLogEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();

        if (operation != null && !operation.isEmpty()) {
            wrapper.eq(OperationLogEntity::getOperation, operation);
        }

        wrapper.orderByDesc(OperationLogEntity::getCreateTime);

        return baseMapper.selectPage(page, wrapper);
    }

    @Override
    public OperationLogEntity getDetail(Long id) {
        return baseMapper.selectById(id);
    }
}
