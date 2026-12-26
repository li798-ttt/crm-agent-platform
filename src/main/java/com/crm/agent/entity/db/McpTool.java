package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * MCP工具注册实体
 * 对应sys_mcp_tool表，存储所有接入平台的工具元数据
 * 包含调用地址、参数Schema、鉴权、超时重试等配置
 */
@Data
@TableName("sys_mcp_tool")
public class McpTool {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 工具名称
     */
    private String toolName;

    /**
     * 工具编码，唯一标识，用于调度匹配
     */
    private String toolCode;

    /**
     * 工具类型分类
     */
    private String toolType;

    /**
     * 工具调用端点地址
     */
    private String endpoint;

    /**
     * 请求参数Schema，JSON格式
     */
    private String requestSchema;

    /**
     * 响应Schema，JSON格式
     */
    private String responseSchema;

    /**
     * 鉴权配置，JSON格式
     */
    private String authConfig;

    /**
     * 超时时间，单位毫秒
     */
    private Integer timeout;

    /**
     * 失败重试次数
     */
    private Integer retryCount;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    private LocalDateTime createTime;
}
