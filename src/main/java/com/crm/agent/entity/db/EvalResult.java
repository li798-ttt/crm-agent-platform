package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 评测结果实体
 * 对应sys_eval_result表，存储评测任务产出的量化指标
 * 包含准确率、召回率、平均耗时、幻觉率与失败用例明细
 */
@Data
@TableName("sys_eval_result")
public class EvalResult {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 评测任务ID
     */
    private Long taskId;

    /**
     * 准确率
     */
    private BigDecimal accuracy;

    /**
     * 召回率
     */
    private BigDecimal recallRate;

    /**
     * 平均响应时间(ms)
     */
    private Integer avgResponseTime;

    /**
     * 幻觉率
     */
    private BigDecimal hallucinationRate;

    /**
     * 各维度得分JSON
     */
    private String detailScore;

    /**
     * 失败用例
     */
    private String failedCases;

    private LocalDateTime createTime;
}
