package com.smartcommunity.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 认证与用户服务：JWT 统一认证、用户与角色权限、房屋绑定。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class AuthUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthUserApplication.class, args);
    }
}
