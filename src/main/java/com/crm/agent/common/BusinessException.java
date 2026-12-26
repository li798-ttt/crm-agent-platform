package com.crm.agent.common;

import lombok.Getter;

/**
 * 业务异常类
 * 用于业务逻辑中主动抛出的可预期异常，区别于系统级异常
 * 异常信息可直接暴露给调用方，无需脱敏处理
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误状态码
     */
    private final Integer code;

    /**
     * 构造业务异常
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 构造业务异常（指定错误码）
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
