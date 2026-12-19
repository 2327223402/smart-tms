package com.zeroone.star.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * <p>
 * 描述：AI 服务模块，集成 DashScope ChatModel 与 MCP 分布式能力
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author 等待幸福
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AiApplication {

    public static void main(String[] args) {
        // 本机 DashVector 集群白名单仅放行 IPv6 出口：优先使用 IPv6 解析（仅影响当前 JVM，无 AAAA 记录时自动回退 IPv4）
        System.setProperty("java.net.preferIPv6Addresses", "true");
        SpringApplication.run(AiApplication.class, args);
    }

}
