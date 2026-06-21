package com.rentguard.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.rentguard.entity.OperationLogEntity;

/**
 * 操作日志服务接口
 * 定义操作日志查询相关的业务逻辑契约
 */
public interface OperationLogService extends IService<OperationLogEntity> {

    /**
     * 分页查询操作日志
     *
     * @param pageNum   页码
     * @param pageSize  每页条数
     * @param operation 操作类型筛选（可选）
     * @return 分页操作日志列表
     */
    IPage<OperationLogEntity> listLogs(Integer pageNum, Integer pageSize, String operation);

    /**
     * 查看单条操作日志详情
     *
     * @param id 日志ID
     * @return 操作日志实体，不存在返回 null
     */
    OperationLogEntity getDetail(Long id);
}
