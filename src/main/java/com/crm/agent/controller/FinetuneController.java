package com.crm.agent.controller;

import com.crm.agent.common.Result;
import com.crm.agent.engine.finetune.FinetuneService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 微调闭环接口
 * 触发意图样本收集与模型微调训练
 */
@RestController
@RequestMapping("/finetune")
@RequiredArgsConstructor
public class FinetuneController {

    private final FinetuneService finetuneService;

    /**
     * 触发微调训练（异步执行）
     */
    @PostMapping("/trigger")
    public Result<Map<String, Object>> trigger(@RequestParam String modelCode,
                                               @RequestParam String version,
                                               @RequestParam(defaultValue = "") String remark) {
        int sampleCount = finetuneService.countUnusedSamples();
        finetuneService.triggerFinetune(modelCode, version, remark);
        return Result.success(Map.of(
                "triggered", true,
                "modelCode", modelCode,
                "version", version,
                "sampleCount", sampleCount
        ));
    }
}
