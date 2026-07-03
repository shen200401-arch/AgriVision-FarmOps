package com.lxy.agrivision.common.controller;

import com.lxy.agrivision.common.api.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Tag(name = "系统健康检查")
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @Operation(summary = "检查后端服务是否正常运行")
    @GetMapping
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("application", "AgriVision-FarmOps");
        data.put("status", "UP");
        data.put("serverTime", LocalDateTime.now());
        data.put("javaVersion", System.getProperty("java.version"));
        return Result.success(data);
    }
}
