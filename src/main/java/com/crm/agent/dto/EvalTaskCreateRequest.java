package com.crm.agent.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * 评测任务创建请求DTO
 * 携带测试用例列表，服务端异步执行评测
 */
@Data
public class EvalTaskCreateRequest {

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    private String taskName;

    /**
     * 任务类型：1-意图识别评测 2-回答质量评测 3-回归测试
     */
    private Integer taskType = 1;

    /**
     * 评测模型版本ID
     */
    private Long modelVersionId;

    /**
     * 评测Prompt版本ID
     */
    private Long promptVersionId;

    /**
     * 测试用例列表
     */
    @Valid
    @NotEmpty(message = "测试用例不能为空")
    private List<TestCaseItem> cases;

    /**
     * 单条测试用例
     */
    @Data
    public static class TestCaseItem {

        /**
         * 用户输入
         */
        @NotBlank(message = "用例输入不能为空")
        private String input;

        /**
         * 预期标准（意图编码或回答质量描述）
         */
        private String expected;
    }
}
