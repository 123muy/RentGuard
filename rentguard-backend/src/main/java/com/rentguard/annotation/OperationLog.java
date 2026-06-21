package com.rentguard.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 标注在Controller方法上，通过AOP自动记录操作日志
 *
 * 使用方式：
 * @OperationLog(value = "新增房源")
 * @PostMapping
 * public Result<Void> add(...) { }
 */
@Target(ElementType.METHOD)         // 作用于方法
@Retention(RetentionPolicy.RUNTIME) // 运行时保留
@Documented
public @interface OperationLog {

    /**
     * 操作描述，如"新增房源"、"删除房源"、"上传文件"、"OCR识别"等
     */
    String value() default "";

    /**
     * 是否记录请求参数，默认true
     * 敏感操作（如登录、修改密码）可设为false
     */
    boolean saveParams() default true;
}