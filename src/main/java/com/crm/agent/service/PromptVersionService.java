package com.crm.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.entity.db.PromptVersion;
import com.crm.agent.engine.prompt.PromptManager;
import com.crm.agent.mapper.PromptVersionMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Prompt版本管理服务
 * 提供Prompt版本的增改查，并联动缓存刷新
 */
@Service
@RequiredArgsConstructor
public class PromptVersionService {

    private final PromptVersionMapper promptVersionMapper;
    private final PromptManager promptManager;

    /**
     * 分页查询Prompt版本
     */
    public Page<PromptVersion> page(int pageNum, int pageSize) {
        return promptVersionMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<PromptVersion>()
                        .orderByDesc(PromptVersion::getCreateTime));
    }

    /**
     * 新增Prompt版本
     */
    public void add(PromptVersion version) {
        promptVersionMapper.insert(version);
    }

    /**
     * 更新Prompt版本，更新后刷新缓存
     */
    public void update(PromptVersion version) {
        promptVersionMapper.updateById(version);
        if (version.getPromptCode() != null) {
            promptManager.refreshCache(version.getPromptCode());
        }
    }

    /**
     * 获取当前生效的Prompt内容
     */
    public String getActive(String promptCode) {
        return promptManager.getActivePrompt(promptCode);
    }

    /**
     * 刷新指定Prompt的缓存
     */
    public void refreshCache(String promptCode) {
        promptManager.refreshCache(promptCode);
    }
}
