package com.smartcommunity.community;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 社区互动服务：论坛邻里互动、评论点赞、便民信息与内容审核。
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class CommunityApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommunityApplication.class, args);
    }
}
