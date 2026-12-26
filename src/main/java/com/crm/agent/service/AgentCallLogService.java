package com.crm.agent.service;

import com.crm.agent.entity.db.AgentCallLog;
import com.crm.agent.mapper.AgentCallLogMapper;
import com.crm.agent.vo.IntentClassifyResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 调用日志服务
 * 独立Bean保障@Async代理生效，异步落库不阻塞对话主流程
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgentCallLogService {

    private final AgentCallLogMapper callLogMapper;

    /**
     * 异步保存调用日志
     *
     * @param sessionId    会话ID
     * @param userInput    用户输入
     * @param intentResult 意图结果
     * @param response     响应内容
     * @param cost         耗时(ms)
     * @param success      是否成功
     * @param errorMsg     错误信息
     */
    @Async("businessExecutor")
    public void saveAsync(Long sessionId, String userInput, IntentClassifyResult intentResult,
                          String response, int cost, boolean success, String errorMsg) {
        try {
            AgentCallLog log = new AgentCallLog();
            log.setSessionId(sessionId);
            log.setUserInput(userInput);
            if (intentResult != null) {
                log.setIntentId(intentResult.getIntentId());
                log.setIntentConfidence(intentResult.getConfidence() == null
                        ? null : BigDecimal.valueOf(intentResult.getConfidence()));
                log.setModelCode(intentResult.getUsedModel());
            }
            log.setResponse(response);
            log.setResponseTime(cost);
            log.setIsSuccess(success ? 1 : 0);
            log.setErrorMsg(errorMsg);
            log.setCreateTime(LocalDateTime.now());
            callLogMapper.insert(log);
        } catch (Exception e) {
            log.error("保存调用日志失败", e);
        }
    }
}
