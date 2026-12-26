package com.crm.agent.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.concurrent.TimeUnit;

/**
 * 限流切面
 * 基于 Redis INCR 实现固定窗口计数器，key = rate:limit:{ip}:{method}
 * 首次计数时设置过期时间，超限抛出业务异常
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class RateLimitAspect {

    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${rate-limit.default-limit:1000}")
    private long defaultLimit;

    @Value("${rate-limit.time-window-seconds:60}")
    private long defaultWindowSeconds;

    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint pjp, RateLimit rateLimit) throws Throwable {
        long limit = rateLimit.limit() > 0 ? rateLimit.limit() : defaultLimit;
        long window = rateLimit.windowSeconds() > 0 ? rateLimit.windowSeconds() : defaultWindowSeconds;

        String key = buildKey(pjp);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, window, TimeUnit.SECONDS);
        }
        if (count != null && count > limit) {
            throw new BusinessException(429, "请求过于频繁，请稍后再试");
        }
        return pjp.proceed();
    }

    private String buildKey(ProceedingJoinPoint pjp) {
        String ip = "unknown";
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs != null && attrs.getRequest() != null) {
            ip = attrs.getRequest().getRemoteAddr();
        }
        return "rate:limit:" + ip + ":" + pjp.getSignature().toShortString();
    }
}
