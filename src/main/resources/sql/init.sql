-- =====================================================================
-- CRM Agent Platform 数据库初始化脚本
-- 数据库：crm_agent_platform（utf8mb4）
-- =====================================================================
CREATE DATABASE IF NOT EXISTS crm_agent_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE crm_agent_platform;

-- 1. 意图定义表
CREATE TABLE IF NOT EXISTS sys_intent (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '意图ID',
    intent_name VARCHAR(128) NOT NULL COMMENT '意图名称',
    intent_code VARCHAR(128) NOT NULL UNIQUE COMMENT '意图编码',
    intent_type TINYINT DEFAULT 1 COMMENT '意图类型：1-通用意图 2-复杂意图',
    description VARCHAR(512) DEFAULT '' COMMENT '意图描述',
    belong_skill_id BIGINT COMMENT '所属技能ID',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_intent_code (intent_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意图定义表';

-- 2. 意图样本表
CREATE TABLE IF NOT EXISTS sys_intent_sample (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '样本ID',
    intent_id BIGINT NOT NULL COMMENT '所属意图ID',
    sample_text TEXT NOT NULL COMMENT '样本文本',
    source_type TINYINT DEFAULT 1 COMMENT '来源：1-人工标注 2-自动泛化 3-线上回流',
    is_used TINYINT DEFAULT 0 COMMENT '是否已用于训练：0-否 1-是',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_intent_id (intent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='意图样本表';

-- 3. 模型版本表
CREATE TABLE IF NOT EXISTS sys_model_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '版本ID',
    model_name VARCHAR(128) NOT NULL COMMENT '模型名称',
    model_code VARCHAR(128) NOT NULL COMMENT '模型编码',
    base_model VARCHAR(128) NOT NULL COMMENT '基座模型',
    version VARCHAR(32) NOT NULL COMMENT '版本号',
    train_sample_count INT DEFAULT 0 COMMENT '训练样本数',
    accuracy DECIMAL(5,4) COMMENT '准确率',
    status TINYINT DEFAULT 0 COMMENT '状态：0-训练中 1-已上线 2-已下线',
    train_log TEXT COMMENT '训练日志',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_model_version (model_code, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='模型版本表';

-- 4. Prompt版本表
CREATE TABLE IF NOT EXISTS sys_prompt_version (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '版本ID',
    prompt_name VARCHAR(128) NOT NULL COMMENT 'Prompt名称',
    prompt_code VARCHAR(128) NOT NULL COMMENT 'Prompt编码',
    version VARCHAR(32) NOT NULL COMMENT '版本号',
    prompt_content TEXT NOT NULL COMMENT 'Prompt内容',
    few_shot_example TEXT COMMENT 'Few-shot示例',
    hallucination_rate DECIMAL(5,4) COMMENT '幻觉率',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_prompt_version (prompt_code, version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Prompt版本表';

-- 5. 评测任务表
CREATE TABLE IF NOT EXISTS sys_eval_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    task_name VARCHAR(128) NOT NULL COMMENT '任务名称',
    task_type TINYINT DEFAULT 1 COMMENT '任务类型：1-意图识别评测 2-回答质量评测 3-回归测试',
    model_version_id BIGINT COMMENT '评测模型版本ID',
    prompt_version_id BIGINT COMMENT '评测Prompt版本ID',
    test_dataset_id BIGINT COMMENT '测试集ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待执行 1-执行中 2-已完成 3-失败',
    total_case INT DEFAULT 0 COMMENT '总用例数',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    finish_time DATETIME COMMENT '完成时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测任务表';

-- 6. 评测结果表
CREATE TABLE IF NOT EXISTS sys_eval_result (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '结果ID',
    task_id BIGINT NOT NULL COMMENT '评测任务ID',
    accuracy DECIMAL(5,4) COMMENT '准确率',
    recall_rate DECIMAL(5,4) COMMENT '召回率',
    avg_response_time INT COMMENT '平均响应时间(ms)',
    hallucination_rate DECIMAL(5,4) COMMENT '幻觉率',
    detail_score TEXT COMMENT '各维度得分JSON',
    failed_cases TEXT COMMENT '失败用例',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评测结果表';

-- 7. MCP工具注册表
CREATE TABLE IF NOT EXISTS sys_mcp_tool (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '工具ID',
    tool_name VARCHAR(128) NOT NULL COMMENT '工具名称',
    tool_code VARCHAR(128) NOT NULL UNIQUE COMMENT '工具编码',
    tool_type VARCHAR(64) NOT NULL COMMENT '工具类型',
    endpoint VARCHAR(512) NOT NULL COMMENT '调用地址',
    request_schema TEXT NOT NULL COMMENT '请求参数Schema',
    response_schema TEXT NOT NULL COMMENT '响应Schema',
    auth_config TEXT COMMENT '鉴权配置JSON',
    timeout INT DEFAULT 3000 COMMENT '超时时间(ms)',
    retry_count INT DEFAULT 2 COMMENT '重试次数',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MCP工具注册表';

-- 8. 技能表
CREATE TABLE IF NOT EXISTS sys_skill (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '技能ID',
    skill_name VARCHAR(128) NOT NULL COMMENT '技能名称',
    skill_code VARCHAR(128) NOT NULL UNIQUE COMMENT '技能编码',
    description VARCHAR(512) DEFAULT '' COMMENT '技能描述',
    bind_tools TEXT COMMENT '绑定工具列表JSON',
    status TINYINT DEFAULT 1 COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='技能表';

-- 9. 会话表
CREATE TABLE IF NOT EXISTS sys_agent_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '会话ID',
    tenant_id BIGINT DEFAULT 0 COMMENT '租户ID',
    user_id VARCHAR(64) NOT NULL COMMENT '用户标识',
    scene VARCHAR(64) DEFAULT 'crm' COMMENT '业务场景',
    status TINYINT DEFAULT 1 COMMENT '状态：1-进行中 0-已结束',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent会话表';

-- 10. 调用日志表
CREATE TABLE IF NOT EXISTS sys_agent_call_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    session_id BIGINT COMMENT '会话ID',
    user_input TEXT NOT NULL COMMENT '用户输入',
    intent_id BIGINT COMMENT '识别意图ID',
    intent_confidence DECIMAL(5,4) COMMENT '意图置信度',
    model_code VARCHAR(128) COMMENT '使用模型',
    tool_calls TEXT COMMENT '工具调用链JSON',
    response TEXT COMMENT '响应内容',
    response_time INT COMMENT '响应耗时(ms)',
    is_success TINYINT DEFAULT 1 COMMENT '是否成功',
    error_msg VARCHAR(512) COMMENT '错误信息',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_create_time (create_time),
    INDEX idx_session_id (session_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent调用日志表';

-- =====================================================================
-- 初始化数据
-- =====================================================================

-- 初始化CRM销售场景意图数据
INSERT INTO sys_intent (intent_name, intent_code, intent_type, description) VALUES
('套餐查询', 'package_query', 1, '查询销售套餐信息、价格、权益'),
('客户信息查询', 'customer_info_query', 1, '查询客户基本信息、跟进记录'),
('业绩统计', 'performance_stats', 1, '查询个人/团队业绩数据'),
('话术推荐', 'script_recommendation', 1, '获取对应场景销售话术'),
('客户跟进创建', 'follow_create', 2, '创建客户跟进记录，同步CRM系统'),
('套餐下单', 'package_order', 2, '完成客户套餐下单与订单创建');

-- 初始化意图样本（用于微调闭环）
INSERT INTO sys_intent_sample (intent_id, sample_text, source_type) VALUES
(1, '58同城这个季度有什么优惠套餐？', 1),
(1, '帮我查下现在在售的套餐和价格', 1),
(1, '套餐里包含哪些权益？', 1),
(1, '还有没有更便宜的套餐推荐', 2),
(2, '查一下客户王总的最近跟进记录', 1),
(2, '客户张三的公司基本信息是什么', 1),
(2, '帮我看看这个客户上次联系是什么时候', 2),
(3, '我这个月业绩完成多少了？', 1),
(3, '团队这个季度的总业绩是多少', 1),
(3, '统计一下我本周的签单量', 2),
(4, '客户嫌贵我该怎么回复？', 1),
(4, '推荐一下逼单话术', 1),
(5, '给客户李四创建一条跟进记录，今天电话沟通了合作意向', 1),
(5, '帮我记录一下刚才和客户的沟通内容', 2),
(6, '给客户王五下单58推广套餐，一年期', 1),
(6, '帮客户下单续费套餐', 2);

-- 初始化MCP工具示例
INSERT INTO sys_mcp_tool (tool_name, tool_code, tool_type, endpoint, request_schema, response_schema, timeout) VALUES
('客户信息查询', 'crm_customer_query', 'crm', 'http://crm-inner/api/customer/info', '{"customer_id":"string"}', '{"code":"int","data":"object"}', 2000),
('套餐列表查询', 'crm_package_list', 'crm', 'http://crm-inner/api/package/list', '{}', '{"code":"int","data":"array"}', 2000),
('业绩数据查询', 'crm_performance_query', 'crm', 'http://crm-inner/api/performance', '{"user_id":"string"}', '{"code":"int","data":"object"}', 3000);

-- 初始化技能
INSERT INTO sys_skill (skill_name, skill_code, description, bind_tools) VALUES
('客户查询技能', 'customer_query_skill', '查询客户信息与跟进记录', '["crm_customer_query"]'),
('销售套餐技能', 'package_query_skill', '查询套餐列表与详情', '["crm_package_list"]'),
('业绩分析技能', 'performance_skill', '查询个人与团队业绩', '["crm_performance_query"]');

-- 初始化模型版本
INSERT INTO sys_model_version (model_name, model_code, base_model, version, status, train_sample_count, accuracy) VALUES
('轻量意图识别模型', 'intent_small', 'Qwen3-4B', 'v1.0.0', 1, 1200, 0.9320),
('通用大语言模型', 'chat_large', 'Qwen-Plus', 'v1.0.0', 1, 0, NULL);

-- 初始化Prompt版本
INSERT INTO sys_prompt_version (prompt_name, prompt_code, version, prompt_content, few_shot_example, status) VALUES
('意图识别Prompt', 'intent_classify', 'v1.0.0',
 '你是专业的CRM场景意图分类专家，请精准识别用户输入的业务意图，仅输出JSON：{"intentCode":"意图编码","confidence":0-1,"isComplex":true/false}',
 '{"intentCode":"package_query","confidence":0.9,"isComplex":false}', 1),
('销售回答Prompt', 'sales_reply', 'v1.0.0',
 '你是58CRM资深销售顾问，请结合客户情况给出专业、有说服力的回答，语气亲切专业，回答简洁有条理。',
 NULL, 1);
