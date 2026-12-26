package com.crm.agent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.Result;
import com.crm.agent.dto.EvalTaskCreateRequest;
import com.crm.agent.entity.db.EvalResult;
import com.crm.agent.entity.db.EvalTask;
import com.crm.agent.service.EvalTaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 评测任务接口
 * 提供评测任务的创建与结果查询
 */
@RestController
@RequestMapping("/eval-task")
@RequiredArgsConstructor
public class EvalTaskController {

    private final EvalTaskService evalTaskService;

    /**
     * 创建评测任务（异步执行）
     */
    @PostMapping("/create")
    public Result<EvalTask> create(@Valid @RequestBody EvalTaskCreateRequest request) {
        return Result.success(evalTaskService.createTask(request));
    }

    /**
     * 分页查询评测任务
     */
    @GetMapping("/page")
    public Result<Page<EvalTask>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(evalTaskService.page(pageNum, pageSize));
    }

    /**
     * 查询评测任务详情
     */
    @GetMapping("/{id}")
    public Result<EvalTask> detail(@PathVariable Long id) {
        return Result.success(evalTaskService.getById(id));
    }

    /**
     * 查询评测结果
     */
    @GetMapping("/{id}/result")
    public Result<EvalResult> result(@PathVariable Long id) {
        return Result.success(evalTaskService.getResult(id));
    }
}
