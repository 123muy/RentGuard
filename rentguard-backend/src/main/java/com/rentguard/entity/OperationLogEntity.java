package com.rentguard.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库表 operation_log
 */
@Data
@TableName("operation_log")
public class OperationLogEntity {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;

    private String username;

    private String operation;

    private String method;

    private String params;

    private String url;

    private String ip;

    private Long duration;

    private Integer status;

    private String errorMsg;

    private String result;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}