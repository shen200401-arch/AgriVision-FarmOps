package com.lxy.agrivision.system.controller;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.system.dto.LoginLogPageQuery;
import com.lxy.agrivision.system.service.SysLogService;
import com.lxy.agrivision.system.vo.LoginLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "登录日志")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/system/login-logs")
@RequiredArgsConstructor
public class SysLoginLogController {

    private final SysLogService logService;

    @Operation(summary = "分页查询登录日志")
    @PreAuthorize("hasAuthority('system:login-log:list')")
    @GetMapping("/page")
    public Result<PageResult<LoginLogVO>> page(@Valid LoginLogPageQuery query) {
        return Result.success(logService.pageLoginLogs(query));
    }
}
