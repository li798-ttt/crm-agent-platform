package com.crm.agent.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 * 标注在Controller方法上，按 IP + 方法维度进行 Redis 计数器限流
 * limit/windowSeconds 为 0 时使用全局配置 rate-limit.*
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 窗口内最大请求次数，0 表示使用全局默认值
     */
    long limit() default 0;

    /**
     * 时间窗口（秒），0 表示使用全局默认值
     */
    long windowSeconds() default 0;
}
