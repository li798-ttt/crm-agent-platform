package com.crm.agent.engine.evaluation;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.crm.agent.entity.db.EvalResult;
import com.crm.agent.entity.db.EvalTask;
import com.crm.agent.mapper.EvalResultMapper;
import com.crm.agent.mapper.EvalTaskMapper;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 全链路评测引擎
 * 支持意图识别准确率、回答质量、回归测试等多维度评测
 * 采用大模型自动打分机制，量化模型与Prompt效果
 * 异步执行，不阻塞主业务流程
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EvaluationEngine {

    @Resource(name = "largeChatModel")
    private ChatLanguageModel judgeModel;

    private final EvalTaskMapper taskMapper;
    private final EvalResultMapper resultMapper;

    /**
     * 异步执行评测任务
     * 更新任务状态，逐用例执行评测，最终生成评测报告
     *
     * @param taskId    评测任务ID
     * @param testCases 测试用例列表
     */
    @Async("businessExecutor")
    public void executeEvaluation(Long taskId, List<EvalCase> testCases) {
        log.info("开始执行评测任务: {}", taskId);
        EvalTask task = new EvalTask();
        task.setId(taskId);
        task.setStatus(1);
        taskMapper.updateById(task);

        try {
            int total = testCases.size();
            int correctCount = 0;
            long totalTime = 0;
            StringBuilder failedCases = new StringBuilder();

            // 逐用例评测
            for (EvalCase testCase : testCases) {
                EvalCaseResult caseResult = evaluateSingleCase(testCase);
                totalTime += caseResult.getResponseTime();
                if (caseResult.isPassed()) {
                    correctCount++;
                } else {
                    failedCases.append(testCase.getInput()).append(";");
                }
            }

            // 计算指标
            BigDecimal accuracy = total == 0 ? BigDecimal.ZERO
                    : BigDecimal.valueOf((double) correctCount / total).setScale(4, RoundingMode.HALF_UP);
            int avgTime = total == 0 ? 0 : (int) (totalTime / total);

            // 保存评测结果
            EvalResult result = new EvalResult();
            result.setTaskId(taskId);
            result.setAccuracy(accuracy);
            result.setRecallRate(accuracy);
            result.setAvgResponseTime(avgTime);
            result.setHallucinationRate(BigDecimal.ZERO);
            result.setFailedCases(failedCases.toString());
            result.setCreateTime(LocalDateTime.now());
            resultMapper.insert(result);

            // 更新任务状态
            task.setStatus(2);
            task.setFinishTime(LocalDateTime.now());
            task.setTotalCase(total);
            taskMapper.updateById(task);
            log.info("评测任务完成: {}, 准确率: {}, 平均耗时: {}ms", taskId, accuracy, avgTime);
        } catch (Exception e) {
            log.error("评测任务执行失败: {}", taskId, e);
            task.setStatus(3);
            task.setFinishTime(LocalDateTime.now());
            taskMapper.updateById(task);
        }
    }

    /**
     * 评测单条用例
     * 调用裁判模型进行打分，判断回答是否符合预期
     */
    private EvalCaseResult evaluateSingleCase(EvalCase testCase) {
        long start = System.currentTimeMillis();
        String judgePrompt = "请作为裁判判断AI回答是否符合预期标准。\n" +
                "用户问题：" + testCase.getInput() + "\n" +
                "预期标准：" + (testCase.getExpected() == null ? "" : testCase.getExpected()) + "\n" +
                "AI回答：" + (testCase.getActual() == null ? "" : testCase.getActual()) + "\n\n" +
                "请输出JSON格式，包含passed字段，值为true或false，并简要说明理由。";

        try {
            AiMessage response = judgeModel.generate(
                    SystemMessage.from("你是严谨的评测裁判，客观判断回答质量"),
                    UserMessage.from(judgePrompt)
            ).content();
            boolean passed = parsePassed(response.text());
            int cost = (int) (System.currentTimeMillis() - start);
            EvalCaseResult result = new EvalCaseResult();
            result.setPassed(passed);
            result.setResponseTime(cost);
            return result;
        } catch (Exception e) {
            log.warn("单条用例评测异常", e);
            EvalCaseResult result = new EvalCaseResult();
            result.setPassed(false);
            result.setResponseTime(0);
            return result;
        }
    }

    /**
     * 从裁判模型输出中解析passed字段
     * 优先提取JSON，失败时降级为关键字匹配
     */
    private boolean parsePassed(String text) {
        try {
            int start = text.indexOf("{");
            int end = text.lastIndexOf("}");
            if (start >= 0 && end > start) {
                JSONObject json = JSONUtil.parseObj(text.substring(start, end + 1));
                return json.getBool("passed", false);
            }
        } catch (Exception ignored) {
            // 降级处理
        }
        return text.contains("true");
    }

    /**
     * 测试用例
     */
    public static class EvalCase {
        private String input;
        private String expected;
        private String actual;

        public String getInput() {
            return input;
        }

        public void setInput(String input) {
            this.input = input;
        }

        public String getExpected() {
            return expected;
        }

        public void setExpected(String expected) {
            this.expected = expected;
        }

        public String getActual() {
            return actual;
        }

        public void setActual(String actual) {
            this.actual = actual;
        }
    }

    /**
     * 单例评测结果
     */
    private static class EvalCaseResult {
        private boolean passed;
        private int responseTime;

        public boolean isPassed() {
            return passed;
        }

        public void setPassed(boolean passed) {
            this.passed = passed;
        }

        public int getResponseTime() {
            return responseTime;
        }

        public void setResponseTime(int responseTime) {
            this.responseTime = responseTime;
        }
    }
}
