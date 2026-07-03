package com.lxy.agrivision.system.controller;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.system.dto.OperationLogPageQuery;
import com.lxy.agrivision.system.service.SysLogService;
import com.lxy.agrivision.system.vo.OperationLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "操作日志")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/system/operation-logs")
@RequiredArgsConstructor
public class SysOperationLogController {

    private final SysLogService logService;

    @Operation(summary = "分页查询操作日志")
    @PreAuthorize("hasAuthority('system:operation-log:list')")
    @GetMapping("/page")
    public Result<PageResult<OperationLogVO>> page(@Valid OperationLogPageQuery query) {
        return Result.success(logService.pageOperationLogs(query));
    }
}
