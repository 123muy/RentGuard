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
 * 操作日志业务实现类 OperationLogServiceImpl
 * 实现 OperationLogService 接口，负责系统操作日志的查询功能
 * 日志一般由AOP切面自动插入数据库，本类只提供分页列表、单条详情查询
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLogEntity>
        implements OperationLogService {

    private static final Logger log = LoggerFactory.getLogger(OperationLogServiceImpl.class);

    /**
     * 分页查询操作日志列表
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @param operation 操作类型筛选条件（如登录、新增房源、删除文件等，可为空）
     * @return 分页日志实体集合
     */
    @Override
    public IPage<OperationLogEntity> listLogs(Integer pageNum, Integer pageSize, String operation) {
        log.debug("操作日志查询：pageNum={}, pageSize={}, operation={}", pageNum, pageSize, operation);

        Page<OperationLogEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLogEntity> wrapper = new LambdaQueryWrapper<>();

        // 如果传入操作类型，精确匹配筛选日志
        if (operation != null && !operation.isEmpty()) {
            wrapper.eq(OperationLogEntity::getOperation, operation);
        }

        wrapper.orderByDesc(OperationLogEntity::getCreateTime);

        // baseMapper = OperationLogMapper，执行分页查询
        return baseMapper.selectPage(page, wrapper);
    }

    /**
     * 根据日志ID查询单条操作日志完整详情
     * @param id 日志主键ID
     * @return 单条操作日志完整实体
     */
    @Override
    public OperationLogEntity getDetail(Long id) {
        // 根据主键ID查询日志记录
        return baseMapper.selectById(id);
    }
}