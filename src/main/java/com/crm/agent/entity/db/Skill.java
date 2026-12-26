package com.crm.agent.entity.db;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 技能实体
 * 对应sys_skill表，将一组MCP工具编排为可复用的业务技能
 * 意图可通过belong_skill_id关联到技能，进而获得其绑定的工具
 */
@Data
@TableName("sys_skill")
public class Skill {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 技能名称
     */
    private String skillName;

    /**
     * 技能编码，唯一标识
     */
    private String skillCode;

    /**
     * 技能描述
     */
    private String description;

    /**
     * 绑定工具列表JSON，如 ["crm_customer_query","crm_package_list"]
     */
    private String bindTools;

    /**
     * 状态：1-启用 0-禁用
     */
    private Integer status;

    private LocalDateTime createTime;
}
