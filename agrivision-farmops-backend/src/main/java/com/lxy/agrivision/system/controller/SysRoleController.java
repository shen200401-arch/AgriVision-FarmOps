package com.lxy.agrivision.system.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.system.dto.RoleCreateRequest;
import com.lxy.agrivision.system.dto.RolePageQuery;
import com.lxy.agrivision.system.dto.RolePermissionAssignRequest;
import com.lxy.agrivision.system.dto.RoleUpdateRequest;
import com.lxy.agrivision.system.service.SysRoleService;
import com.lxy.agrivision.system.vo.RoleVO;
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

@Tag(name = "系统角色管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/system/roles")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @Operation(summary = "分页查询角色")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/page")
    public Result<PageResult<RoleVO>> page(@Valid RolePageQuery query) {
        return Result.success(roleService.page(query));
    }

    @Operation(summary = "查询角色详情")
    @PreAuthorize("hasAuthority('system:role:list')")
    @GetMapping("/{id}")
    public Result<RoleVO> detail(@PathVariable Long id) {
        return Result.success(roleService.getDetail(id));
    }

    @Operation(summary = "新增角色")
    @OperationLogRecord(module = "角色管理", operation = "新增角色")
    @PreAuthorize("hasAuthority('system:role:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody RoleCreateRequest request) {
        return Result.success(roleService.create(request));
    }

    @Operation(summary = "修改角色")
    @OperationLogRecord(module = "角色管理", operation = "修改角色")
    @PreAuthorize("hasAuthority('system:role:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RoleUpdateRequest request) {
        roleService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "删除角色")
    @OperationLogRecord(module = "角色管理", operation = "删除角色")
    @PreAuthorize("hasAuthority('system:role:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return Result.success();
    }

    @Operation(summary = "分配角色权限")
    @OperationLogRecord(module = "角色管理", operation = "分配角色权限")
    @PreAuthorize("hasAuthority('system:role:assign')")
    @PutMapping("/{id}/permissions")
    public Result<Void> assignPermissions(@PathVariable Long id,
                                          @Valid @RequestBody RolePermissionAssignRequest request) {
        roleService.assignPermissions(id, request);
        return Result.success();
    }
}
