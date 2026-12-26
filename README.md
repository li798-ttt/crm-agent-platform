# 58CRM Agent Platform

58CRM 一站式 Agent 开发与运行平台。基于 Spring Boot 3 + MyBatis-Plus + Redis + LangChain4j，
实现"意图识别 → 推理执行 → 工具调用 → 日志回流 → 评测微调"的 Agent 全链路闭环。

## 技术栈

| 组件 | 版本 | 说明 |
| --- | --- | --- |
| Java | 17 | JDK 17 |
| Spring Boot | 3.2.5 | Web / Validation / AOP / Data Redis |
| MyBatis-Plus | 3.5.5 | ORM（spring-boot3 starter） |
| MySQL | 8.x | 业务库 `crm_agent_platform` |
| Redis | 6/7 | 缓存 / 限流 |
| LangChain4j | 0.31.0 | 大模型接入（OpenAI 兼容协议） |
| Hutool | 5.8.27 | 工具库（HTTP / JSON） |

## 快速启动

1. 初始化数据库：执行 `src/main/resources/sql/init.sql`（含建表与种子数据）
2. 修改 `application.yml`：
   - `spring.datasource` 数据库连接
   - `spring.data.redis` Redis 连接
   - `ai.*.api-key` 替换为 DashScope（或其他 OpenAI 兼容网关）的 API Key
3. 启动应用：

```bash
mvn spring-boot:run
```

4. 接口前缀：`http://localhost:8081/agent`

## 核心接口

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| Agent对话 | POST | `/agent/v1/agent/chat` | 意图识别 + 推理执行 + 工具调用 |
| 意图管理 | GET/POST/PUT/DELETE | `/agent/intent/**` | 意图 CRUD 与样本管理 |
| 工具管理 | GET/POST/PUT/DELETE | `/agent/mcp-tool/**` | MCP 工具注册与分页查询 |
| 模型版本 | GET/POST | `/agent/model-version/**` | 模型版本管理与上下线 |
| Prompt版本 | GET/POST/PUT | `/agent/prompt-version/**` | Prompt 版本化管理与缓存刷新 |
| 评测任务 | POST/GET | `/agent/eval-task/**` | 创建/查询评测任务与结果 |
| 微调闭环 | POST | `/agent/finetune/trigger` | 收集未使用样本触发微调 |

### 对话请求示例

```bash
curl -X POST http://localhost:8081/agent/v1/agent/chat \
  -H "Content-Type: application/json" \
  -d '{"userId":"u10001","userInput":"查一下客户王总的最近跟进记录"}'
```

## 核心设计

- **双层意图识别**（`engine.intent`）：小模型（qwen3-4b）快速分类，置信度低于阈值或复杂意图时升级大模型（qwen-plus）
- **多范式推理**（`engine.reasoning`）：通用意图走 ReAct 循环，复杂意图走 Plan 规划执行
- **MCP 协议模块**（`engine.mcp`）：工具注册表驱动 + 上下文拦截器 + 重试/超时/鉴权
- **Prompt 工程化**（`engine.prompt`）：版本化 + Redis 缓存 + 即时刷新
- **评测闭环**（`engine.evaluation`）：大模型裁判打分，异步执行，产出准确率/召回率/耗时
- **微调闭环**（`engine.finetune`）：收集未使用样本 → 触发训练 → 样本标记已用 → 版本上线
- **限流**（`common.RateLimitAspect`）：Redis 计数器 + IP 维度滑动窗口

## 注意事项

- 参考文档中 `ai.small-model.timeout: 200ms` 会导致小模型必然超时降级，本项目调整为 `5000ms`
- `engine.mcp.McpToolExecutor` 已修复按 `tool_code` 查询工具配置（原参考代码 `selectOne(null)` 会随机取一条）
- JSON 解析统一使用 Hutool（参考代码直接使用 fastjson，但 pom 中未引入该依赖）
- 模型调用失败均有降级兜底，不影响主流程
