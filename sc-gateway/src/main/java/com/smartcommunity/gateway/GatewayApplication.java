package com.smartcommunity.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API 网关入口：负责路由转发、JWT 统一鉴权、流控与跨域。
 */
@SpringBootApplication
@EnableDiscoveryClient
@ConfigurationPropertiesScan("com.smartcommunity.gateway")
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
