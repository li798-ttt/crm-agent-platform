package com.crm.agent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.Result;
import com.crm.agent.entity.db.PromptVersion;
import com.crm.agent.service.PromptVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Prompt版本管理接口
 * 提供Prompt版本的分页查询、增改与缓存刷新
 */
@RestController
@RequestMapping("/prompt-version")
@RequiredArgsConstructor
public class PromptVersionController {

    private final PromptVersionService promptVersionService;

    /**
     * 分页查询Prompt版本
     */
    @GetMapping("/page")
    public Result<Page<PromptVersion>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(promptVersionService.page(pageNum, pageSize));
    }

    /**
     * 新增Prompt版本
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody PromptVersion version) {
        promptVersionService.add(version);
        return Result.success();
    }

    /**
     * 更新Prompt版本
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody PromptVersion version) {
        promptVersionService.update(version);
        return Result.success();
    }

    /**
     * 获取当前生效的Prompt内容
     */
    @GetMapping("/active")
    public Result<String> active(@RequestParam String promptCode) {
        return Result.success(promptVersionService.getActive(promptCode));
    }

    /**
     * 刷新Prompt缓存
     */
    @PostMapping("/refresh-cache")
    public Result<Void> refreshCache(@RequestParam String promptCode) {
        promptVersionService.refreshCache(promptCode);
        return Result.success();
    }
}
