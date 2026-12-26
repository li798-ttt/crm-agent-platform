package com.crm.agent.service;

import com.crm.agent.dto.AgentChatRequest;
import com.crm.agent.engine.intent.DualLayerIntentClassifier;
import com.crm.agent.engine.reasoning.ReasoningEngine;
import com.crm.agent.entity.db.AgentSession;
import com.crm.agent.mapper.AgentSessionMapper;
import com.crm.agent.vo.AgentChatResponse;
import com.crm.agent.vo.IntentClassifyResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Agent核心服务
 * 统筹意图识别、推理执行、日志记录全流程
 * 是平台对外提供对话能力的主入口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final DualLayerIntentClassifier intentClassifier;
    private final ReasoningEngine reasoningEngine;
    private final AgentSessionMapper sessionMapper;
    private final AgentCallLogService callLogService;

    /**
     * 处理Agent对话请求
     * 执行链路：会话创建 → 意图识别 → 推理模式选择 → 内容生成 → 日志记录
     *
     * @param request 对话请求
     * @return 对话响应
     */
    public AgentChatResponse chat(AgentChatRequest request) {
        long startTime = System.currentTimeMillis();
        String userInput = request.getUserInput();

        // 0. 会话不存在时自动创建
        Long sessionId = request.getSessionId();
        if (sessionId == null) {
            AgentSession session = new AgentSession();
            session.setUserId(request.getUserId());
            session.setScene(request.getScene() == null || request.getScene().isEmpty() ? "crm" : request.getScene());
            session.setStatus(1);
            sessionMapper.insert(session);
            sessionId = session.getId();
        }

        // 1. 双层意图识别（异常兜底默认意图）
        IntentClassifyResult intentResult;
        try {
            intentResult = intentClassifier.classify(userInput);
        } catch (Exception e) {
            log.error("意图识别异常，降级为默认意图", e);
            intentResult = new IntentClassifyResult();
            intentResult.setIntentCode("default_chat");
            intentResult.setConfidence(0.0);
            intentResult.setUsedModel("large");
            intentResult.setComplexIntent(false);
        }

        // 2. 根据意图复杂度选择推理模式
        String responseContent;
        List<String> availableTools = List.of("crm_customer_query", "crm_package_list", "crm_performance_query");
        try {
            if (Boolean.TRUE.equals(intentResult.getComplexIntent())) {
                // 复杂意图走Plan模式
                responseContent = reasoningEngine.planReasoning(userInput, "", availableTools);
            } else {
                // 通用意图走ReAct模式
                responseContent = reasoningEngine.reactReasoning(userInput, "", availableTools);
            }
        } catch (Exception e) {
            log.error("推理执行异常", e);
            responseContent = "抱歉，服务暂时不可用，请稍后重试。";
        }

        // 3. 计算耗时
        int cost = (int) (System.currentTimeMillis() - startTime);

        // 4. 异步记录调用日志
        callLogService.saveAsync(sessionId, userInput, intentResult, responseContent, cost, true, null);

        // 5. 构建响应
        AgentChatResponse response = new AgentChatResponse();
        response.setSessionId(sessionId);
        response.setIntentCode(intentResult.getIntentCode());
        response.setConfidence(intentResult.getConfidence());
        response.setContent(responseContent);
        response.setResponseTime(cost);
        response.setReplyTime(LocalDateTime.now());
        return response;
    }
}
