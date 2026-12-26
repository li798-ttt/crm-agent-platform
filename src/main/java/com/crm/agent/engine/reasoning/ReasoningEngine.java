package com.crm.agent.engine.reasoning;

import cn.hutool.json.JSONUtil;
import com.crm.agent.engine.mcp.McpContextInterceptor;
import com.crm.agent.engine.mcp.McpToolExecutor;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 多范式推理引擎
 * 集成ReAct、Plan两种推理模式，根据意图复杂度自动切换
 * ReAct模式：思考-行动-观察循环，适用于多工具调用的复杂任务
 * Plan模式：先规划再执行，适用于长链路多步骤任务
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReasoningEngine {

    @Resource(name = "largeChatModel")
    private ChatLanguageModel chatModel;

    private final McpToolExecutor toolExecutor;
    private final McpContextInterceptor contextInterceptor;

    /**
     * 最大推理轮次，防止无限循环
     */
    private static final int MAX_STEPS = 5;

    /**
     * 内置可调度工具编码列表（用于Plan步骤解析）
     */
    private static final List<String> KNOWN_TOOLS = List.of(
            "crm_customer_query", "crm_package_list", "crm_performance_query"
    );

    /**
     * 执行ReAct模式推理
     * 循环执行：思考是否需要调用工具 → 调用工具 → 观察结果 → 生成最终答案
     * 适用于需要多工具协作、信息补充的复杂场景
     */
    public String reactReasoning(String userInput, String context, List<String> availableTools) {
        List<ChatMessage> messages = new ArrayList<>();
        // 构建系统提示词，定义ReAct规则与工具信息
        String systemPrompt = buildReActSystemPrompt(availableTools);
        messages.add(SystemMessage.from(systemPrompt));
        messages.add(UserMessage.from("用户输入：" + userInput + "\n上下文：" + context));

        String currentContext = context;
        for (int step = 0; step < MAX_STEPS; step++) {
            // 模型推理
            AiMessage aiMessage = chatModel.generate(messages).content();
            messages.add(aiMessage);

            // 解析是否需要调用工具
            ToolCallInfo toolCall = parseToolCall(aiMessage.text());
            if (toolCall == null) {
                // 无需工具，返回最终答案
                return extractFinalAnswer(aiMessage.text());
            }

            // 执行工具调用
            try {
                String enhancedContext = contextInterceptor.beforeInvoke(currentContext, toolCall.toolCode);
                McpToolExecutor.McpToolResult result = toolExecutor.execute(
                        toolCall.toolCode,
                        toolCall.params,
                        enhancedContext
                );
                currentContext = contextInterceptor.afterInvoke(currentContext, result);
                // 将工具结果加入对话
                messages.add(UserMessage.from("工具执行结果：" + result.getResponseData()));
                log.info("ReAct第{}步调用工具: {}, 执行成功", step + 1, toolCall.toolCode);
            } catch (Exception e) {
                messages.add(UserMessage.from("工具执行失败：" + e.getMessage()));
                log.warn("ReAct工具调用失败: {}", e.getMessage());
            }
        }

        // 达到最大轮次，强制生成答案
        AiMessage finalMessage = chatModel.generate(messages).content();
        return extractFinalAnswer(finalMessage.text());
    }

    /**
     * 执行Plan模式推理
     * 先让模型生成执行计划，再按计划逐步执行工具调用
     * 适用于步骤明确的长链路任务
     */
    public String planReasoning(String userInput, String context, List<String> availableTools) {
        // 第一步：生成执行计划
        String planPrompt = "请根据用户需求，结合可用工具，生成逐步执行计划。\n" +
                "可用工具：" + String.join(",", availableTools) + "\n" +
                "用户需求：" + userInput + "\n" +
                "输出格式：每一步一行，格式为 步骤序号: 工具编码 - 参数说明";

        AiMessage planMessage = chatModel.generate(
                SystemMessage.from("你是任务规划专家，请生成清晰的执行步骤"),
                UserMessage.from(planPrompt)
        ).content();
        List<String> steps = parsePlanSteps(planMessage.text());
        log.info("Plan模式生成执行计划，共{}步", steps.size());

        // 第二步：按计划逐步执行
        String currentContext = context;
        StringBuilder resultBuilder = new StringBuilder();
        for (int i = 0; i < steps.size(); i++) {
            String step = steps.get(i);
            ToolCallInfo toolCall = parseStepTool(step);
            if (toolCall != null) {
                try {
                    String enhancedContext = contextInterceptor.beforeInvoke(currentContext, toolCall.toolCode);
                    McpToolExecutor.McpToolResult result = toolExecutor.execute(
                            toolCall.toolCode,
                            toolCall.params,
                            enhancedContext
                    );
                    currentContext = contextInterceptor.afterInvoke(currentContext, result);
                    resultBuilder.append("步骤").append(i + 1).append("执行结果：")
                            .append(result.getResponseData()).append("\n");
                } catch (Exception e) {
                    resultBuilder.append("步骤").append(i + 1).append("执行失败：")
                            .append(e.getMessage()).append("\n");
                }
            }
        }

        // 第三步：汇总结果生成最终回答
        String finalPrompt = "请根据以下执行结果，整理成自然语言回答用户问题。\n" +
                "用户问题：" + userInput + "\n" +
                "执行结果：\n" + resultBuilder;
        return chatModel.generate(UserMessage.from(finalPrompt)).content().text();
    }

    /**
     * 构建ReAct系统提示词
     * 定义工具调用格式与思考流程
     */
    private String buildReActSystemPrompt(List<String> tools) {
        return "你是具备工具调用能力的智能助手，请遵循ReAct模式处理用户请求。\n" +
                "可用工具：" + String.join(",", tools) + "\n\n" +
                "执行规则：\n" +
                "1. 先思考是否需要调用工具获取信息\n" +
                "2. 需要调用工具时，输出格式：<|ToolCall|>{\"tool_code\":\"xxx\",\"params\":{}}\n" +
                "3. 不需要工具时，输出格式：<|FinalAnswer|>你的回答内容\n" +
                "4. 每次只调用一个工具，根据工具返回结果继续思考";
    }

    /**
     * 解析模型输出中的工具调用
     */
    private ToolCallInfo parseToolCall(String text) {
        int start = text.indexOf("<|ToolCall|>");
        if (start < 0) {
            return null;
        }
        int end = text.indexOf("\n", start);
        if (end < 0) {
            end = text.length();
        }
        try {
            String jsonStr = text.substring(start + "<|ToolCall|>".length(), end).trim();
            Map<String, Object> map = JSONUtil.parseObj(jsonStr);
            ToolCallInfo info = new ToolCallInfo();
            info.toolCode = (String) map.get("tool_code");
            Object paramsObj = map.get("params");
            if (paramsObj instanceof Map) {
                info.params = new HashMap<>((Map<String, Object>) paramsObj);
            } else {
                info.params = new HashMap<>();
            }
            return info;
        } catch (Exception e) {
            log.warn("工具调用解析失败: {}", text);
            return null;
        }
    }

    /**
     * 提取最终答案
     */
    private String extractFinalAnswer(String text) {
        int start = text.indexOf("<|FinalAnswer|>");
        if (start >= 0) {
            return text.substring(start + "<|FinalAnswer|>".length()).trim();
        }
        return text.trim();
    }

    /**
     * 解析计划步骤
     */
    private List<String> parsePlanSteps(String planText) {
        String[] lines = planText.split("\n");
        List<String> steps = new ArrayList<>();
        for (String line : lines) {
            if (line.matches("^\\d+[:.、].*")) {
                steps.add(line);
            }
        }
        return steps;
    }

    /**
     * 解析单步中的工具调用
     * 从步骤文本中匹配已知工具编码并提取参数说明
     */
    private ToolCallInfo parseStepTool(String step) {
        ToolCallInfo info = new ToolCallInfo();
        String detected = null;
        for (String code : KNOWN_TOOLS) {
            if (step.contains(code)) {
                detected = code;
                break;
            }
        }
        if (detected == null) {
            // 未识别到工具，按默认客户查询兜底
            info.toolCode = "crm_customer_query";
            info.params = Map.of("customer_id", "demo");
            return info;
        }
        info.toolCode = detected;
        info.params = new HashMap<>();
        // 提取 "- 参数说明" 或 "参数说明" 之后的文本作为入参
        String arg = null;
        int dashIdx = step.indexOf('-');
        int colonIdx = step.indexOf(':');
        int sepIdx = Math.max(dashIdx, colonIdx);
        if (sepIdx >= 0 && sepIdx + 1 < step.length()) {
            arg = step.substring(sepIdx + 1).trim();
        }
        if (arg != null && !arg.isEmpty()) {
            if ("crm_customer_query".equals(detected)) {
                info.params.put("customer_id", arg);
            } else if ("crm_performance_query".equals(detected)) {
                info.params.put("user_id", arg);
            } else {
                info.params.put("query", arg);
            }
        }
        return info;
    }

    /**
     * 工具调用信息内部类
     */
    private static class ToolCallInfo {
        String toolCode;
        Map<String, Object> params;
    }
}
