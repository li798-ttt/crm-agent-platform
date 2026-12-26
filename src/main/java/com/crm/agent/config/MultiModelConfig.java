package com.crm.agent.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

/**
 * 多模型配置类
 * 分别配置轻量小模型与通用大模型两个Bean
 * 小模型用于通用意图识别，保障低时延；大模型用于复杂推理与生成
 * 兼容任何 OpenAI 兼容协议网关（DashScope/通义/私有化网关等）
 */
@Configuration
public class MultiModelConfig {

    @Value("${ai.small-model.base-url}")
    private String smallBaseUrl;

    @Value("${ai.small-model.api-key}")
    private String smallApiKey;

    @Value("${ai.small-model.model-name}")
    private String smallModelName;

    @Value("${ai.small-model.temperature}")
    private Double smallTemperature;

    @Value("${ai.small-model.max-tokens}")
    private Integer smallMaxTokens;

    @Value("${ai.small-model.timeout}")
    private Duration smallTimeout;

    @Value("${ai.large-model.base-url}")
    private String largeBaseUrl;

    @Value("${ai.large-model.api-key}")
    private String largeApiKey;

    @Value("${ai.large-model.model-name}")
    private String largeModelName;

    @Value("${ai.large-model.temperature}")
    private Double largeTemperature;

    @Value("${ai.large-model.max-tokens}")
    private Integer largeMaxTokens;

    @Value("${ai.large-model.timeout}")
    private Duration largeTimeout;

    /**
     * 小模型Bean
     * 低时延配置，用于通用意图分类等简单任务
     * 控制温度为0.1，保障输出稳定性
     */
    @Bean(name = "smallChatModel")
    public ChatLanguageModel smallChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(smallBaseUrl)
                .apiKey(smallApiKey)
                .modelName(smallModelName)
                .temperature(smallTemperature)
                .maxTokens(smallMaxTokens)
                .timeout(smallTimeout)
                .logRequests(false)
                .logResponses(false)
                .build();
    }

    /**
     * 大模型Bean
     * 主模型，用于复杂推理、内容生成、工具调用等场景
     */
    @Bean(name = "largeChatModel")
    @Primary
    public ChatLanguageModel largeChatModel() {
        return OpenAiChatModel.builder()
                .baseUrl(largeBaseUrl)
                .apiKey(largeApiKey)
                .modelName(largeModelName)
                .temperature(largeTemperature)
                .maxTokens(largeMaxTokens)
                .timeout(largeTimeout)
                .logRequests(false)
                .logResponses(false)
                .build();
    }
}
