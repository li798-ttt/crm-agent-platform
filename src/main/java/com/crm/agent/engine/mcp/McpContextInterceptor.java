package com.crm.agent.engine.mcp;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * MCP上下文拦截器
 * 在工具调用前后统一处理上下文的注入与回填
 * 解决长链路多工具调用中的上下文丢失问题
 * 保障多轮工具调用间的信息一致性
 */
@Slf4j
@Component
public class McpContextInterceptor {

    /**
     * 调用前拦截：注入标准化上下文
     * 将会话信息、历史交互、用户信息等封装为标准上下文结构
     * 透传给下游工具，保障工具执行时具备完整上下文
     *
     * @param context  原始上下文
     * @param toolCode 目标工具编码
     * @return 增强后的上下文
     */
    public String beforeInvoke(String context, String toolCode) {
        try {
            JSONObject contextObj;
            if (JSONUtil.isJson(context)) {
                contextObj = JSONUtil.parseObj(context);
            } else {
                contextObj = new JSONObject();
                contextObj.set("text", context == null ? "" : context);
            }
            // 注入标准MCP上下文字段
            contextObj.set("_tool_code", toolCode);
            contextObj.set("_invoke_time", System.currentTimeMillis());
            return contextObj.toString();
        } catch (Exception e) {
            log.warn("上下文前置处理失败，使用原始上下文", e);
            return context;
        }
    }

    /**
     * 调用后拦截：回填工具结果到上下文
     * 将工具返回结果合并到全局上下文中
     * 保障后续工具调用能感知前置工具的执行结果
     *
     * @param context    原始上下文
     * @param toolResult 工具执行结果
     * @return 更新后的上下文
     */
    public String afterInvoke(String context, McpToolExecutor.McpToolResult toolResult) {
        try {
            JSONObject contextObj;
            if (JSONUtil.isJson(context)) {
                contextObj = JSONUtil.parseObj(context);
            } else {
                contextObj = new JSONObject();
                contextObj.set("text", context == null ? "" : context);
            }
            // 回填工具结果
            JSONObject toolResultObj = new JSONObject();
            toolResultObj.set("success", toolResult.isSuccess());
            toolResultObj.set("data", toolResult.getResponseData());
            toolResultObj.set("cost", toolResult.getResponseTime());
            contextObj.set("_tool_result_" + toolResult.getToolCode(), toolResultObj);
            return contextObj.toString();
        } catch (Exception e) {
            log.warn("上下文回填失败", e);
            return context;
        }
    }
}
