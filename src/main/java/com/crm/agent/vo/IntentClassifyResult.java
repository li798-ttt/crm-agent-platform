package com.crm.agent.vo;

import lombok.Data;

/**
 * 意图分类结果VO
 * 封装双层意图识别的输出结果
 */
@Data
public class IntentClassifyResult {

    /**
     * 意图ID
     */
    private Long intentId;

    /**
     * 意图编码
     */
    private String intentCode;

    /**
     * 置信度 0-1
     */
    private Double confidence;

    /**
     * 使用模型：small/large
     */
    private String usedModel;

    /**
     * 是否为复杂意图
     */
    private Boolean complexIntent;
}
