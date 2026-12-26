package com.crm.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crm.agent.common.BusinessException;
import com.crm.agent.dto.EvalTaskCreateRequest;
import com.crm.agent.engine.evaluation.EvaluationEngine;
import com.crm.agent.engine.intent.DualLayerIntentClassifier;
import com.crm.agent.entity.db.EvalResult;
import com.crm.agent.entity.db.EvalTask;
import com.crm.agent.mapper.EvalResultMapper;
import com.crm.agent.mapper.EvalTaskMapper;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 评测任务服务
 * 创建评测任务：为每个用例生成实际回答后，异步交给评测引擎打分
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EvalTaskService {

    @Resource(name = "largeChatModel")
    private ChatLanguageModel chatModel;

    private final EvalTaskMapper taskMapper;
    private final EvalResultMapper resultMapper;
    private final EvaluationEngine evaluationEngine;
    private final DualLayerIntentClassifier intentClassifier;

    /**
     * 创建评测任务并异步执行
     */
    public EvalTask createTask(EvalTaskCreateRequest request) {
        EvalTask task = new EvalTask();
        task.setTaskName(request.getTaskName());
        task.setTaskType(request.getTaskType() == null ? 1 : request.getTaskType());
        task.setModelVersionId(request.getModelVersionId());
        task.setPromptVersionId(request.getPromptVersionId());
        task.setStatus(0);
        task.setTotalCase(request.getCases().size());
        taskMapper.insert(task);

        // 为每个用例生成实际回答
        List<EvaluationEngine.EvalCase> cases = new ArrayList<>();
        for (EvalTaskCreateRequest.TestCaseItem item : request.getCases()) {
            EvaluationEngine.EvalCase evalCase = new EvaluationEngine.EvalCase();
            evalCase.setInput(item.getInput());
            evalCase.setExpected(item.getExpected());
            evalCase.setActual(generateActual(item.getInput(), task.getTaskType()));
            cases.add(evalCase);
        }

        // 异步执行评测
        evaluationEngine.executeEvaluation(task.getId(), cases);
        return task;
    }

    /**
     * 生成实际回答
     * 意图识别评测输出意图编码，其余输出大模型回答
     */
    private String generateActual(String input, Integer taskType) {
        try {
            if (taskType != null && taskType == 1) {
                return intentClassifier.classify(input).getIntentCode();
            }
            return chatModel.generate(UserMessage.from(input)).content().text();
        } catch (Exception e) {
            log.warn("生成实际回答失败, input={}", input, e);
            return "";
        }
    }

    /**
     * 分页查询评测任务
     */
    public Page<EvalTask> page(int pageNum, int pageSize) {
        return taskMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<EvalTask>().orderByDesc(EvalTask::getCreateTime));
    }

    /**
     * 查询评测任务详情
     */
    public EvalTask getById(Long id) {
        EvalTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException("评测任务不存在: " + id);
        }
        return task;
    }

    /**
     * 查询评测结果（最新一条）
     */
    public EvalResult getResult(Long taskId) {
        EvalResult result = resultMapper.selectOne(
                new LambdaQueryWrapper<EvalResult>()
                        .eq(EvalResult::getTaskId, taskId)
                        .orderByDesc(EvalResult::getCreateTime)
                        .last("LIMIT 1"));
        if (result == null) {
            throw new BusinessException("评测结果尚未生成，请稍后重试");
        }
        return result;
    }
}
