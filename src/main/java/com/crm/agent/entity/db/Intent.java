package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 意图定义实体
 * 对应sys_intent表，存储业务场景下的全部意图分类
 * 区分通用与复杂两类，分别对应大小模型处理链路
 */
@Data
@TableName("sys_intent")
public class Intent {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 意图名称，用于前端展示与管理
     */
    private String intentName;

    /**
     * 意图编码，唯一标识，用于路由匹配
     */
    private String intentCode;

    /**
     * 意图类型：1-通用意图 2-复杂意图
     */
    private Integer intentType;

    /**
     * 意图描述
     */
    private String description;

    /**
     * 所属技能ID
     */
    private Long belongSkillId;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
