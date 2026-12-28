package com.smartcommunity.property;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 物业服务：缴费、报修工单（含 AI 优先级判定模块）、公告、投诉建议与资产管理。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class PropertyApplication {

    public static void main(String[] args) {
        SpringApplication.run(PropertyApplication.class, args);
    }
}
