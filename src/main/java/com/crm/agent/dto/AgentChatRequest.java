package com.crm.agent.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Agent对话请求DTO
 * 封装业务系统调用Agent的请求参数
 */
@Data
public class AgentChatRequest {

    /**
     * 会话ID，首次可为空，服务端自动创建
     */
    private Long sessionId;

    /**
     * 用户标识
     */
    @NotBlank(message = "用户标识不能为空")
    private String userId;

    /**
     * 用户输入内容
     */
    @NotBlank(message = "用户输入不能为空")
    private String userInput;

    /**
     * 业务场景
     */
    private String scene = "crm";
}
