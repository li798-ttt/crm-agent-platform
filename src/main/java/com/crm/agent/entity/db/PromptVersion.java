package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Prompt版本实体
 * 对应sys_prompt_version表，实现Prompt版本化管理
 * 支持回滚、AB测试与效果追踪
 */
@Data
@TableName("sys_prompt_version")
public class PromptVersion {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Prompt名称
     */
    private String promptName;

    /**
     * Prompt编码
     */
    private String promptCode;

    /**
     * 版本号
     */
    private String version;

    /**
     * Prompt主体内容
     */
    private String promptContent;

    /**
     * Few-shot示例内容
     */
    private String fewShotExample;

    /**
     * 幻觉率指标
     */
    private BigDecimal hallucinationRate;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    private LocalDateTime createTime;
}
