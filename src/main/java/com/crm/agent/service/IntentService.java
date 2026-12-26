package com.crm.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crm.agent.entity.db.Intent;
import com.crm.agent.entity.db.IntentSample;
import com.crm.agent.mapper.IntentMapper;
import com.crm.agent.mapper.IntentSampleMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 意图管理服务
 * 提供意图CRUD与意图样本管理，样本用于微调闭环训练语料
 */
@Service
@RequiredArgsConstructor
public class IntentService {

    private final IntentMapper intentMapper;
    private final IntentSampleMapper sampleMapper;

    /**
     * 获取全部意图
     */
    public List<Intent> listIntents() {
        return intentMapper.selectList(
                new LambdaQueryWrapper<Intent>().orderByDesc(Intent::getCreateTime));
    }

    /**
     * 获取启用意图
     */
    public List<Intent> listEnabledIntents() {
        return intentMapper.selectList(
                new LambdaQueryWrapper<Intent>().eq(Intent::getStatus, 1));
    }

    /**
     * 新增意图
     */
    public void addIntent(Intent intent) {
        intentMapper.insert(intent);
    }

    /**
     * 更新意图
     */
    public void updateIntent(Intent intent) {
        intentMapper.updateById(intent);
    }

    /**
     * 删除意图
     */
    public void deleteIntent(Long id) {
        intentMapper.deleteById(id);
    }

    /**
     * 查询意图样本
     */
    public List<IntentSample> listSamples(Long intentId) {
        return sampleMapper.selectList(
                new LambdaQueryWrapper<IntentSample>()
                        .eq(intentId != null, IntentSample::getIntentId, intentId)
                        .orderByDesc(IntentSample::getCreateTime));
    }

    /**
     * 新增意图样本
     */
    public void addSample(Long intentId, String sampleText, Integer sourceType) {
        IntentSample sample = new IntentSample();
        sample.setIntentId(intentId);
        sample.setSampleText(sampleText);
        sample.setSourceType(sourceType == null ? 1 : sourceType);
        sample.setIsUsed(0);
        sampleMapper.insert(sample);
    }
}
