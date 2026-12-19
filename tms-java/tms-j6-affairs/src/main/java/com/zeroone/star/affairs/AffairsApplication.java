package com.zeroone.star.affairs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * <p>
 * 描述：车务管理服务启动类
 * </p>
 * <p>版权：&copy;01星球</p>
 * <p>地址：01星球总部</p>
 *
 * @author Serendipity
 * @version 1.0.0
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AffairsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AffairsApplication.class, args);
    }
}
