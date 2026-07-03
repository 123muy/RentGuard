package com.rentguard.common.exception;

import lombok.Getter;
// lombok @Getter：自动生成 code、message 的getter方法，不用手写getCode()
@Getter
public class BusinessException extends RuntimeException {
    // 继承运行时异常，不用在方法上throws声明，业务代码直接throw

    /** 自定义错误码：400参数错误、401未登录、500业务失败等 */
    private final int code;
    /** 给前端展示的错误文字提示 */
    private final String message;

    // 构造1：指定错误码 + 错误信息
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    // 构造2：只传错误信息，默认错误码400（通用参数错误）
    public BusinessException(String message) {
        super(message);
        this.code = 400;
        this.message = message;
    }

    // 构造3：错误码+信息+原始异常堆栈（用来包装底层异常）
    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}