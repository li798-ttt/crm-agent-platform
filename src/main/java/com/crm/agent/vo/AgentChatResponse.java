package com.crm.agent.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent对话响应VO
 */
@Data
public class AgentChatResponse {

    /**
     * 会话ID
     */
    private Long sessionId;

    /**
     * 识别意图编码
     */
    private String intentCode;

    /**
     * 意图置信度
     */
    private Double confidence;

    /**
     * 响应内容
     */
    private String content;

    /**
     * 响应耗时(ms)
     */
    private Integer responseTime;

    /**
     * 响应时间
     */
    private LocalDateTime replyTime;
}
