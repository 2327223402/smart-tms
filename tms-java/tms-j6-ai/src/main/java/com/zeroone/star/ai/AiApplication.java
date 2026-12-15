package com.zeroone.star.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * <p>
 * 描述：AI 服务模块，集成 DashScope ChatModel 与 MCP 分布式能力
 * </p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AiApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiApplication.class, args);
    }

}
