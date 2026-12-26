package com.crm.agent.engine.intent;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.crm.agent.common.BusinessException;
import com.crm.agent.entity.db.Intent;
import com.crm.agent.mapper.IntentMapper;
import com.crm.agent.vo.IntentClassifyResult;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 双层意图识别器
 * 第一层：小模型快速分类通用意图，保障低时延
 * 第二层：置信度不足或复杂意图路由至大模型精细识别
 * 通过置信度阈值动态切换，兼顾效率与精度
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DualLayerIntentClassifier {

    @Resource(name = "smallChatModel")
    private ChatLanguageModel smallChatModel;

    @Resource(name = "largeChatModel")
    private ChatLanguageModel largeChatModel;

    private final IntentMapper intentMapper;

    /**
     * 置信度阈值，低于该值则升级到大模型识别
     */
    @Value("${ai.intent.confidence-threshold}")
    private double confidenceThreshold;

    /**
     * 默认意图编码
     */
    @Value("${ai.intent.default-intent}")
    private String defaultIntent;

    /**
     * 执行意图识别
     * 先走小模型快速分类，置信度达标则直接返回
     * 置信度不足或识别为复杂意图则走大模型二次确认
     *
     * @param userInput 用户输入文本
     * @return 意图分类结果
     */
    public IntentClassifyResult classify(String userInput) {
        if (StrUtil.isBlank(userInput)) {
            throw new BusinessException("用户输入不能为空");
        }

        // 第一步：小模型快速识别
        IntentClassifyResult smallResult = classifyBySmallModel(userInput);
        log.debug("小模型识别结果: 意图={}, 置信度={}", smallResult.getIntentCode(), smallResult.getConfidence());

        // 置信度达标且为通用意图，直接返回
        if (smallResult.getConfidence() >= confidenceThreshold && !smallResult.getComplexIntent()) {
            return smallResult;
        }

        // 第二步：升级到大模型精细识别
        log.debug("置信度不足或为复杂意图，升级大模型识别");
        IntentClassifyResult largeResult = classifyByLargeModel(userInput);
        log.debug("大模型识别结果: 意图={}, 置信度={}", largeResult.getIntentCode(), largeResult.getConfidence());
        return largeResult;
    }

    /**
     * 小模型意图识别
     * 基于Few-shot提示词让小模型输出意图编码与置信度
     * 严格控制输出格式，便于解析
     */
    private IntentClassifyResult classifyBySmallModel(String userInput) {
        List<Intent> intents = loadEnabledIntents();
        String intentDesc = intents.stream()
                .map(i -> i.getIntentCode() + ": " + i.getDescription())
                .collect(Collectors.joining("\n"));

        String systemPrompt = "你是专业的意图分类助手，请从以下意图列表中选择最匹配用户输入的意图。\n" +
                "意图列表：\n" + intentDesc + "\n\n" +
                "输出格式要求：仅返回JSON格式，包含intentCode和confidence两个字段，" +
                "confidence为0到1之间的小数。不要输出其他内容。";

        try {
            AiMessage response = smallChatModel.generate(
                    SystemMessage.from(systemPrompt),
                    UserMessage.from(userInput)
            ).content();
            return parseIntentResult(response.text(), intents, "small");
        } catch (Exception e) {
            log.warn("小模型识别异常，降级返回默认意图", e);
            return buildDefaultResult("small");
        }
    }

    /**
     * 大模型意图识别
     * 识别精度更高，支持复杂意图判定
     */
    private IntentClassifyResult classifyByLargeModel(String userInput) {
        List<Intent> intents = loadEnabledIntents();
        String intentDesc = intents.stream()
                .map(i -> i.getIntentCode() + "[" + (i.getIntentType() == 2 ? "复杂" : "通用") + "]: " + i.getDescription())
                .collect(Collectors.joining("\n"));

        String systemPrompt = "你是专业的CRM场景意图分类专家，请精准识别用户输入的业务意图。\n" +
                "意图列表：\n" + intentDesc + "\n\n" +
                "请结合销售业务场景语义进行判断，输出JSON格式，包含intentCode、confidence、isComplex三个字段。";

        try {
            AiMessage response = largeChatModel.generate(
                    SystemMessage.from(systemPrompt),
                    UserMessage.from(userInput)
            ).content();
            return parseIntentResult(response.text(), intents, "large");
        } catch (Exception e) {
            log.error("大模型识别异常", e);
            return buildDefaultResult("large");
        }
    }

    /**
     * 加载全部启用的意图
     */
    private List<Intent> loadEnabledIntents() {
        return intentMapper.selectList(null).stream()
                .filter(i -> i.getStatus() != null && i.getStatus() == 1)
                .collect(Collectors.toList());
    }

    /**
     * 解析模型返回的意图结果
     * 提取JSON中的意图编码与置信度，匹配数据库实体
     * 解析失败则返回默认意图兜底
     */
    private IntentClassifyResult parseIntentResult(String modelOutput, List<Intent> intents, String modelType) {
        IntentClassifyResult result = new IntentClassifyResult();
        result.setUsedModel(modelType);
        try {
            String jsonStr = extractJson(modelOutput);
            JSONObject json = JSONUtil.parseObj(jsonStr);
            String intentCode = json.getStr("intentCode");
            double confidence = json.getDouble("confidence", 0.0);
            boolean isComplex = json.getBool("isComplex", false);

            Intent matchIntent = intents.stream()
                    .filter(i -> i.getIntentCode().equals(intentCode))
                    .findFirst()
                    .orElse(null);

            if (matchIntent != null) {
                result.setIntentId(matchIntent.getId());
                result.setIntentCode(intentCode);
                result.setConfidence(confidence);
                result.setComplexIntent(isComplex || matchIntent.getIntentType() == 2);
            } else {
                result.setIntentCode(defaultIntent);
                result.setConfidence(0.5);
                result.setComplexIntent(false);
            }
        } catch (Exception e) {
            log.warn("意图结果解析失败，原始输出: {}", modelOutput);
            result.setIntentCode(defaultIntent);
            result.setConfidence(0.3);
            result.setComplexIntent(false);
        }
        return result;
    }

    /**
     * 从文本中提取JSON字符串
     * 处理模型输出包含额外描述的情况
     */
    private String extractJson(String text) {
        int start = text.indexOf("{");
        int end = text.lastIndexOf("}");
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    /**
     * 构建默认意图结果
     * 异常兜底使用
     */
    private IntentClassifyResult buildDefaultResult(String modelType) {
        IntentClassifyResult result = new IntentClassifyResult();
        result.setIntentCode(defaultIntent);
        result.setConfidence(0.0);
        result.setUsedModel(modelType);
        result.setComplexIntent(false);
        return result;
    }
}
