package com.lxy.agrivision.farm.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.FarmBasePageQuery;
import com.lxy.agrivision.farm.dto.FarmBaseSaveRequest;
import com.lxy.agrivision.farm.service.FarmBaseService;
import com.lxy.agrivision.farm.vo.FarmBaseVO;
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

@Tag(name = "农场基地管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/farm/bases")
@RequiredArgsConstructor
public class FarmBaseController {

    private final FarmBaseService farmBaseService;

    @Operation(summary = "分页查询农场基地")
    @PreAuthorize("hasAuthority('farm:base:list')")
    @GetMapping("/page")
    public Result<PageResult<FarmBaseVO>> page(@Valid FarmBasePageQuery query) {
        return Result.success(farmBaseService.page(query));
    }

    @Operation(summary = "查询农场基地详情")
    @PreAuthorize("hasAuthority('farm:base:list')")
    @GetMapping("/{id}")
    public Result<FarmBaseVO> detail(@PathVariable Long id) {
        return Result.success(farmBaseService.getDetail(id));
    }

    @Operation(summary = "新增农场基地")
    @OperationLogRecord(module = "农场基地管理", operation = "新增农场基地")
    @PreAuthorize("hasAuthority('farm:base:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody FarmBaseSaveRequest request) {
        return Result.success(farmBaseService.create(request));
    }

    @Operation(summary = "修改农场基地")
    @OperationLogRecord(module = "农场基地管理", operation = "修改农场基地")
    @PreAuthorize("hasAuthority('farm:base:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody FarmBaseSaveRequest request) {
        farmBaseService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除农场基地")
    @OperationLogRecord(module = "农场基地管理", operation = "删除农场基地")
    @PreAuthorize("hasAuthority('farm:base:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        farmBaseService.delete(id);
        return Result.success();
    }

    @Operation(summary = "启用或禁用农场基地")
    @OperationLogRecord(module = "农场基地管理", operation = "修改农场状态")
    @PreAuthorize("hasAuthority('farm:base:status')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody EnableStatusRequest request) {
        farmBaseService.updateStatus(id, request);
        return Result.success();
    }
}
