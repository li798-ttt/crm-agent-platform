package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 模型版本实体
 * 对应sys_model_version表，管理模型迭代全生命周期
 * 记录基座、版本、效果指标与上线状态
 */
@Data
@TableName("sys_model_version")
public class ModelVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称
     */
    private String modelName;

    /**
     * 模型编码
     */
    private String modelCode;

    /**
     * 基座模型
     */
    private String baseModel;

    /**
     * 版本号，语义化版本规范
     */
    private String version;

    /**
     * 训练样本数量
     */
    private Integer trainSampleCount;

    /**
     * 评测准确率
     */
    private BigDecimal accuracy;

    /**
     * 状态：0-训练中 1-已上线 2-已下线
     */
    private Integer status;

    /**
     * 训练日志
     */
    private String trainLog;

    private LocalDateTime createTime;
}
