package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评测任务实体
 * 对应sys_eval_task表，记录评测任务的类型、关联版本与执行状态
 * 支持意图识别评测、回答质量评测、回归测试三类
 */
@Data
@TableName("sys_eval_task")
public class EvalTask {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务类型：1-意图识别评测 2-回答质量评测 3-回归测试
     */
    private Integer taskType;

    /**
     * 评测模型版本ID
     */
    private Long modelVersionId;

    /**
     * 评测Prompt版本ID
     */
    private Long promptVersionId;

    /**
     * 测试集ID
     */
    private Long testDatasetId;

    /**
     * 状态：0-待执行 1-执行中 2-已完成 3-失败
     */
    private Integer status;

    /**
     * 总用例数
     */
    private Integer totalCase;

    private LocalDateTime createTime;

    private LocalDateTime finishTime;
}
