package com.crm.agent.engine.prompt;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crm.agent.entity.db.PromptVersion;
import com.crm.agent.mapper.PromptVersionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Prompt管理器
 * 实现Prompt的版本化管理、缓存加速与动态加载
 * 支持按编码获取当前生效版本，便于灰度发布与回滚
 * 降低大模型业务场景下的幻觉率，提升输出稳定性
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PromptManager {

    private final PromptVersionMapper promptVersionMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Prompt缓存前缀
     */
    private static final String CACHE_PREFIX = "prompt:version:";

    /**
     * 缓存过期时间，单位小时
     */
    private static final long CACHE_HOURS = 24;

    /**
     * 获取指定编码的当前生效Prompt
     * 优先从缓存读取，缓存未命中则查询数据库
     *
     * @param promptCode Prompt编码
     * @return Prompt内容
     */
    public String getActivePrompt(String promptCode) {
        String cacheKey = CACHE_PREFIX + promptCode;
        // 查缓存
        Object cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return cached.toString();
        }

        // 查数据库，取最新启用版本
        PromptVersion version = promptVersionMapper.selectOne(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getPromptCode, promptCode)
                        .eq(PromptVersion::getStatus, 1)
                        .orderByDesc(PromptVersion::getCreateTime)
                        .last("LIMIT 1")
        );
        if (version == null) {
            log.warn("未找到生效的Prompt: {}", promptCode);
            return "";
        }

        // 写入缓存
        String content = buildFullPrompt(version);
        redisTemplate.opsForValue().set(cacheKey, content, CACHE_HOURS, TimeUnit.HOURS);
        return content;
    }

    /**
     * 构建完整Prompt
     * 拼接主体内容与Few-shot示例
     */
    private String buildFullPrompt(PromptVersion version) {
        StringBuilder sb = new StringBuilder(version.getPromptContent());
        if (version.getFewShotExample() != null && !version.getFewShotExample().isEmpty()) {
            sb.append("\n\n参考示例：\n").append(version.getFewShotExample());
        }
        return sb.toString();
    }

    /**
     * 刷新Prompt缓存
     * 版本更新后调用，保障实时生效
     */
    public void refreshCache(String promptCode) {
        String cacheKey = CACHE_PREFIX + promptCode;
        redisTemplate.delete(cacheKey);
        log.info("Prompt缓存已刷新: {}", promptCode);
    }
}
