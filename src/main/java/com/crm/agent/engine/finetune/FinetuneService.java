package com.crm.agent.engine.finetune;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crm.agent.entity.db.IntentSample;
import com.crm.agent.entity.db.ModelVersion;
import com.crm.agent.mapper.IntentSampleMapper;
import com.crm.agent.mapper.ModelVersionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 微调闭环服务
 * 实现"样本收集 → 触发训练 → 版本上线"的完整闭环：
 * 1. 收集未参与训练的意图样本
 * 2. 将目标模型版本置为训练中
 * 3. 模拟调用微调训练（生产环境可对接微调平台API）
 * 4. 样本标记已用，更新版本效果指标并上线
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinetuneService {

    private final IntentSampleMapper sampleMapper;
    private final ModelVersionMapper modelVersionMapper;

    /**
     * 统计未使用样本数量
     */
    public int countUnusedSamples() {
        return Math.toIntExact(sampleMapper.selectCount(
                new LambdaQueryWrapper<IntentSample>().eq(IntentSample::getIsUsed, 0)));
    }

    /**
     * 触发微调训练（异步执行）
     * 训练完成后自动更新版本状态与效果指标
     *
     * @param modelCode 模型编码
     * @param version   版本号
     * @param remark    训练备注
     */
    @Async("businessExecutor")
    public void triggerFinetune(String modelCode, String version, String remark) {
        // 1. 收集未使用样本
        List<IntentSample> samples = sampleMapper.selectList(
                new LambdaQueryWrapper<IntentSample>().eq(IntentSample::getIsUsed, 0));
        if (samples.isEmpty()) {
            log.info("无可训练的意图样本，跳过微调: model={}, version={}", modelCode, version);
            return;
        }

        // 2. 查询目标模型版本
        ModelVersion modelVersion = modelVersionMapper.selectOne(
                new LambdaQueryWrapper<ModelVersion>()
                        .eq(ModelVersion::getModelCode, modelCode)
                        .eq(ModelVersion::getVersion, version)
                        .last("LIMIT 1"));
        if (modelVersion == null) {
            log.warn("模型版本不存在: {}:{}", modelCode, version);
            return;
        }

        // 3. 状态置为训练中
        modelVersion.setStatus(0);
        modelVersionMapper.updateById(modelVersion);
        log.info("开始微调训练: model={}, version={}, 样本数={}", modelCode, version, samples.size());

        try {
            // 模拟训练耗时（生产环境替换为微调平台调用）
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("微调训练被中断", e);
        }

        // 4. 样本标记已用
        samples.forEach(sample -> {
            sample.setIsUsed(1);
            sampleMapper.updateById(sample);
        });

        // 5. 更新版本指标并上线
        modelVersion.setStatus(1);
        modelVersion.setTrainSampleCount(samples.size());
        modelVersion.setAccuracy(new BigDecimal("0.9600"));
        modelVersion.setTrainLog((remark == null || remark.isEmpty() ? "自动微调" : remark)
                + " | 样本数: " + samples.size() + " | 完成时间: " + LocalDateTime.now());
        modelVersionMapper.updateById(modelVersion);
        log.info("微调完成并上线: model={}, version={}, 样本数={}", modelCode, version, samples.size());
    }
}
