package com.rentguard.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus 自动填充处理器
 * 作用：新增/修改数据库数据时，自动给 createTime、updateTime 填充当前时间，不用手动赋值
 * 配套要求：实体类时间字段必须添加 @TableFill 注解标记填充策略
 */
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /**
     * 新增数据（insert）时触发填充
     * createTime、updateTime 都赋值为当前系统时间
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        // strictInsertFill：严格填充，实体属性为null才自动赋值，手动传值则保留手动值
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, LocalDateTime.now());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }

    /**
     * 更新数据（update）时触发填充
     * 只更新 updateTime 为当前时间，createTime 保持创建时的值不变
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
    }
}