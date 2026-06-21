package com.rentguard.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.rentguard.common.result.Result;
import com.rentguard.entity.OperationLogEntity;
import com.rentguard.service.OperationLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 * 提供操作日志的分页查询接口
 */
@RestController
@RequestMapping("/log")
public class OperationLogController {

    private static final Logger log = LoggerFactory.getLogger(OperationLogController.class);

    private final OperationLogService operationLogService;

    public OperationLogController(OperationLogService operationLogService) {
        this.operationLogService = operationLogService;
    }

    /**
     * 分页查询操作日志
     *
     * 请求方式：GET
     * 请求路径：/api/log
     *
     * @param pageNum   页码（默认1）
     * @param pageSize  每页条数（默认10）
     * @param operation 操作类型筛选（可选）
     * @return 分页操作日志列表
     */
    @GetMapping
    public Result<IPage<OperationLogEntity>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                                   @RequestParam(required = false) String operation) {
        log.debug("操作日志查询：pageNum={}, pageSize={}, operation={}", pageNum, pageSize, operation);
        IPage<OperationLogEntity> page = operationLogService.listLogs(pageNum, pageSize, operation);
        return Result.success(page);
    }

    /**
     * 查看单条操作日志详情
     */
    @GetMapping("/{id}")
    public Result<OperationLogEntity> detail(@PathVariable Long id) {
        OperationLogEntity operationLog = operationLogService.getDetail(id);
        if (operationLog == null) {
            return Result.error(404, "日志记录不存在");
        }
        return Result.success(operationLog);
    }
}
