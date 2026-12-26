package com.crm.agent;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * CRM Agent平台启动入口
 * 启用异步支持，支撑高并发场景下的异步日志、评测、微调等任务
 */
@SpringBootApplication
@MapperScan("com.crm.agent.mapper")
@EnableAsync
public class CrmAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(CrmAgentApplication.class, args);
    }
}
