package com.crm.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.entity.db.McpTool;
import com.crm.agent.mapper.McpToolMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * MCP工具管理服务
 * 提供工具的增删改查与状态管理
 */
@Service
@RequiredArgsConstructor
public class McpToolService {

    private final McpToolMapper toolMapper;

    /**
     * 分页查询工具列表
     */
    public Page<McpTool> listTools(int pageNum, int pageSize) {
        Page<McpTool> page = new Page<>(pageNum, pageSize);
        return toolMapper.selectPage(page,
                new LambdaQueryWrapper<McpTool>()
                        .orderByDesc(McpTool::getCreateTime)
        );
    }

    /**
     * 获取全部启用的工具
     */
    public List<McpTool> listEnabledTools() {
        return toolMapper.selectList(
                new LambdaQueryWrapper<McpTool>()
                        .eq(McpTool::getStatus, 1)
        );
    }

    /**
     * 新增工具
     */
    public void addTool(McpTool tool) {
        toolMapper.insert(tool);
    }

    /**
     * 更新工具
     */
    public void updateTool(McpTool tool) {
        toolMapper.updateById(tool);
    }

    /**
     * 删除工具
     */
    public void deleteTool(Long id) {
        toolMapper.deleteById(id);
    }
}
