package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 意图样本实体
 * 对应sys_intent_sample表，作为意图模型微调的训练语料
 * 来源包括人工标注、自动泛化、线上回流，用isUsed标记是否已参与训练
 */
@Data
@TableName("sys_intent_sample")
public class IntentSample {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属意图ID
     */
    private Long intentId;

    /**
     * 样本文本
     */
    private String sampleText;

    /**
     * 来源：1-人工标注 2-自动泛化 3-线上回流
     */
    private Integer sourceType;

    /**
     * 是否已用于训练：0-否 1-是
     */
    private Integer isUsed;

    private LocalDateTime createTime;
}
