package com.crm.agent.controller;

import com.crm.agent.common.Result;
import com.crm.agent.entity.db.Intent;
import com.crm.agent.entity.db.IntentSample;
import com.crm.agent.service.IntentService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 意图管理接口
 * 提供意图与样本的查询、管理能力
 */
@RestController
@RequestMapping("/intent")
@RequiredArgsConstructor
public class IntentController {

    private final IntentService intentService;

    /**
     * 获取全部意图列表
     */
    @GetMapping("/list")
    public Result<List<Intent>> listIntents() {
        return Result.success(intentService.listIntents());
    }

    /**
     * 新增意图
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody Intent intent) {
        intentService.addIntent(intent);
        return Result.success();
    }

    /**
     * 更新意图
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody Intent intent) {
        intentService.updateIntent(intent);
        return Result.success();
    }

    /**
     * 删除意图
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        intentService.deleteIntent(id);
        return Result.success();
    }

    /**
     * 查询意图样本列表
     */
    @GetMapping("/{id}/samples")
    public Result<List<IntentSample>> samples(@PathVariable Long id) {
        return Result.success(intentService.listSamples(id));
    }

    /**
     * 新增意图样本
     */
    @PostMapping("/{id}/samples")
    public Result<Void> addSample(@PathVariable Long id,
                                  @RequestParam String sampleText,
                                  @RequestParam(defaultValue = "1") Integer sourceType) {
        intentService.addSample(id, sampleText, sourceType);
        return Result.success();
    }
}
