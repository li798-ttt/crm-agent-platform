package com.crm.agent.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.Result;
import com.crm.agent.entity.db.McpTool;
import com.crm.agent.service.McpToolService;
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
 * MCP工具管理接口
 * 提供工具的增删改查能力
 */
@RestController
@RequestMapping("/mcp-tool")
@RequiredArgsConstructor
public class McpToolController {

    private final McpToolService toolService;

    /**
     * 分页查询工具列表
     */
    @GetMapping("/page")
    public Result<Page<McpTool>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.success(toolService.listTools(pageNum, pageSize));
    }

    /**
     * 查询全部启用工具
     */
    @GetMapping("/enabled")
    public Result<List<McpTool>> enabled() {
        return Result.success(toolService.listEnabledTools());
    }

    /**
     * 新增工具
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody McpTool tool) {
        toolService.addTool(tool);
        return Result.success();
    }

    /**
     * 更新工具
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody McpTool tool) {
        toolService.updateTool(tool);
        return Result.success();
    }

    /**
     * 删除工具
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        toolService.deleteTool(id);
        return Result.success();
    }
}
