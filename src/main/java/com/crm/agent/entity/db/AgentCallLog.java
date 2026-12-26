package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 调用日志实体
 * 对应sys_agent_call_log表，记录每一次Agent调用的全链路信息
 * 用于效果分析、问题排查与数据回流
 */
@Data
@TableName("sys_agent_call_log")
public class AgentCallLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 关联会话ID
     */
    private Long sessionId;

    /**
     * 用户输入原文
     */
    private String userInput;

    /**
     * 识别出的意图ID
     */
    private Long intentId;

    /**
     * 意图识别置信度
     */
    private BigDecimal intentConfidence;

    /**
     * 使用的模型编码
     */
    private String modelCode;

    /**
     * 工具调用链路，JSON格式存储
     */
    private String toolCalls;

    /**
     * 最终响应内容
     */
    private String response;

    /**
     * 响应耗时，单位毫秒
     */
    private Integer responseTime;

    /**
     * 是否调用成功
     */
    private Integer isSuccess;

    /**
     * 错误信息
     */
    private String errorMsg;

    private LocalDateTime createTime;
}
