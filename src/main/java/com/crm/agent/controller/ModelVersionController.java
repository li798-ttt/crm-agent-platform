package com.crm.agent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.Result;
import com.crm.agent.entity.db.ModelVersion;
import com.crm.agent.service.ModelVersionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 模型版本管理接口
 * 提供模型版本的分页查询与上下线管理
 */
@RestController
@RequestMapping("/model-version")
@RequiredArgsConstructor
public class ModelVersionController {

    private final ModelVersionService modelVersionService;

    /**
     * 分页查询模型版本
     */
    @GetMapping("/page")
    public Result<Page<ModelVersion>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(modelVersionService.page(pageNum, pageSize));
    }

    /**
     * 查询已上线模型版本
     */
    @GetMapping("/enabled")
    public Result<List<ModelVersion>> enabled() {
        return Result.success(modelVersionService.listEnabled());
    }

    /**
     * 上线模型版本
     */
    @PostMapping("/{id}/online")
    public Result<ModelVersion> online(@PathVariable Long id) {
        return Result.success(modelVersionService.online(id));
    }

    /**
     * 下线模型版本
     */
    @PostMapping("/{id}/offline")
    public Result<ModelVersion> offline(@PathVariable Long id) {
        return Result.success(modelVersionService.offline(id));
    }
}
