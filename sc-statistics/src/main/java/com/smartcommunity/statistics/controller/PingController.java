package com.smartcommunity.statistics.controller;

import com.smartcommunity.common.api.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 骨架自检接口：用于验证服务启动、Nacos 注册与调用链路是否通畅。
 */
@RestController
@RequestMapping("/internal")
public class PingController {

    @Value("${spring.application.name}")
    private String serviceName;

    @Value("${server.port}")
    private String port;

    @GetMapping("/ping")
    public Result<Map<String, Object>> ping() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("service", serviceName);
        data.put("port", port);
        data.put("time", OffsetDateTime.now().toString());
        return Result.ok(data);
    }
}
