package com.lxy.agrivision.system.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.system.dto.PermissionCreateRequest;
import com.lxy.agrivision.system.dto.PermissionUpdateRequest;
import com.lxy.agrivision.system.service.SysPermissionService;
import com.lxy.agrivision.system.vo.PermissionTreeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "系统权限管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/system/permissions")
@RequiredArgsConstructor
public class SysPermissionController {

    private final SysPermissionService permissionService;

    @Operation(summary = "查询权限树")
    @PreAuthorize("hasAuthority('system:permission:list')")
    @GetMapping("/tree")
    public Result<List<PermissionTreeVO>> tree() {
        return Result.success(permissionService.tree());
    }

    @Operation(summary = "查询权限详情")
    @PreAuthorize("hasAuthority('system:permission:list')")
    @GetMapping("/{id}")
    public Result<PermissionTreeVO> detail(@PathVariable Long id) {
        return Result.success(permissionService.getDetail(id));
    }

    @Operation(summary = "新增权限")
    @OperationLogRecord(module = "权限管理", operation = "新增权限")
    @PreAuthorize("hasAuthority('system:permission:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody PermissionCreateRequest request) {
        return Result.success(permissionService.create(request));
    }

    @Operation(summary = "修改权限")
    @OperationLogRecord(module = "权限管理", operation = "修改权限")
    @PreAuthorize("hasAuthority('system:permission:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PermissionUpdateRequest request) {
        permissionService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除权限")
    @OperationLogRecord(module = "权限管理", operation = "删除权限")
    @PreAuthorize("hasAuthority('system:permission:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        permissionService.delete(id);
        return Result.success();
    }
}
