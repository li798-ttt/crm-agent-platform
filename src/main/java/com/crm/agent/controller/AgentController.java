package com.crm.agent.controller;

import com.crm.agent.common.RateLimit;
import com.crm.agent.common.Result;
import com.crm.agent.dto.AgentChatRequest;
import com.crm.agent.service.AgentService;
import com.crm.agent.vo.AgentChatResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Agent对话接口
 * 对外提供统一的Agent调用入口
 * 供CRM等业务系统集成调用
 */
@RestController
@RequestMapping("/v1/agent")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;

    /**
     * 发送对话请求
     * 业务系统主调用接口
     */
    @PostMapping("/chat")
    @RateLimit(limit = 100, windowSeconds = 60)
    public Result<AgentChatResponse> chat(@Valid @RequestBody AgentChatRequest request) {
        return Result.success(agentService.chat(request));
    }
}
