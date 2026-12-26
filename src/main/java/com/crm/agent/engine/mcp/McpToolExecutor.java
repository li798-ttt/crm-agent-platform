package com.crm.agent.engine.mcp;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.crm.agent.common.BusinessException;
import com.crm.agent.entity.db.McpTool;
import com.crm.agent.mapper.McpToolMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * MCP工具执行器
 * 遵循MCP协议规范实现工具的标准化调用
 * 内置重试机制、超时控制、异常兜底与结果结构化解析
 * 通过统一封装屏蔽各业务系统接口差异
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class McpToolExecutor {

    private final McpToolMapper toolMapper;

    /**
     * 执行工具调用
     * 根据工具编码查询配置，组装请求并执行HTTP调用
     * 失败自动重试，达到重试次数后抛出异常
     *
     * @param toolCode 工具编码
     * @param params   调用参数
     * @param context  上下文信息
     * @return 工具执行结果
     */
    public McpToolResult execute(String toolCode, Map<String, Object> params, String context) {
        McpTool tool = toolMapper.selectOne(new LambdaQueryWrapper<McpTool>()
                .eq(McpTool::getToolCode, toolCode)
                .last("LIMIT 1"));
        if (tool == null || tool.getStatus() != 1) {
            throw new BusinessException("工具不存在或已禁用: " + toolCode);
        }

        int retryCount = tool.getRetryCount() == null ? 0 : tool.getRetryCount();
        Exception lastException = null;
        for (int i = 0; i <= retryCount; i++) {
            try {
                return doExecute(tool, params, context);
            } catch (Exception e) {
                lastException = e;
                log.warn("工具调用失败，第{}次重试，工具: {}", i + 1, toolCode, e);
            }
        }
        throw new BusinessException("工具调用失败，已重试" + retryCount + "次: " + lastException.getMessage());
    }

    /**
     * 实际执行HTTP调用
     * 注入鉴权信息与上下文，按工具配置的Schema发起请求
     * 不修改调用方传入的params，避免并发场景下的参数污染
     */
    private McpToolResult doExecute(McpTool tool, Map<String, Object> params, String context) {
        long start = System.currentTimeMillis();
        try {
            // 构建请求体（拷贝参数），注入上下文信息
            Map<String, Object> requestBody = new HashMap<>();
            if (params != null) {
                requestBody.putAll(params);
            }
            requestBody.put("_context", context);

            HttpRequest request = HttpRequest.post(tool.getEndpoint())
                    .header("Content-Type", "application/json")
                    .body(JSONUtil.toJsonStr(requestBody))
                    .timeout(tool.getTimeout());

            // 注入鉴权信息
            if (tool.getAuthConfig() != null && !tool.getAuthConfig().isEmpty()) {
                Map<String, String> auth = JSONUtil.toBean(tool.getAuthConfig(), Map.class);
                auth.forEach(request::header);
            }

            HttpResponse response = request.execute();
            int cost = (int) (System.currentTimeMillis() - start);

            if (!response.isOk()) {
                throw new BusinessException("工具HTTP请求失败，状态码: " + response.getStatus());
            }

            String body = response.body();
            McpToolResult result = new McpToolResult();
            result.setSuccess(true);
            result.setResponseData(body);
            result.setResponseTime(cost);
            result.setToolCode(tool.getToolCode());
            log.debug("工具调用成功，工具: {}, 耗时: {}ms", tool.getToolCode(), cost);
            return result;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("工具调用异常: " + e.getMessage());
        }
    }

    /**
     * MCP工具执行结果
     */
    public static class McpToolResult {
        private boolean success;
        private String toolCode;
        private String responseData;
        private int responseTime;
        private String errorMsg;

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getToolCode() {
            return toolCode;
        }

        public void setToolCode(String toolCode) {
            this.toolCode = toolCode;
        }

        public String getResponseData() {
            return responseData;
        }

        public void setResponseData(String responseData) {
            this.responseData = responseData;
        }

        public int getResponseTime() {
            return responseTime;
        }

        public void setResponseTime(int responseTime) {
            this.responseTime = responseTime;
        }

        public String getErrorMsg() {
            return errorMsg;
        }

        public void setErrorMsg(String errorMsg) {
            this.errorMsg = errorMsg;
        }
    }
}
