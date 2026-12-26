package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Agent会话实体
 * 对应sys_agent_session表，标识一次业务场景下的连续对话
 * 以user_id + scene 维度区分，支持多租户隔离
 */
@Data
@TableName("sys_agent_session")
public class AgentSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 租户ID
     */
    private Long tenantId;

    /**
     * 用户标识
     */
    private String userId;

    /**
     * 业务场景
     */
    private String scene;

    /**
     * 状态：1-进行中 0-已结束
     */
    private Integer status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
