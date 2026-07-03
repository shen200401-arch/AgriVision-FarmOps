package com.lxy.agrivision.farm.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.GreenhousePageQuery;
import com.lxy.agrivision.farm.dto.GreenhouseSaveRequest;
import com.lxy.agrivision.farm.service.FarmGreenhouseService;
import com.lxy.agrivision.farm.vo.GreenhouseVO;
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

@Tag(name = "农场温室管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/farm/greenhouses")
@RequiredArgsConstructor
public class FarmGreenhouseController {

    private final FarmGreenhouseService greenhouseService;

    @Operation(summary = "分页查询温室")
    @PreAuthorize("hasAuthority('farm:greenhouse:list')")
    @GetMapping("/page")
    public Result<PageResult<GreenhouseVO>> page(@Valid GreenhousePageQuery query) {
        return Result.success(greenhouseService.page(query));
    }

    @Operation(summary = "查询温室详情")
    @PreAuthorize("hasAuthority('farm:greenhouse:list')")
    @GetMapping("/{id}")
    public Result<GreenhouseVO> detail(@PathVariable Long id) {
        return Result.success(greenhouseService.getDetail(id));
    }

    @Operation(summary = "新增温室")
    @OperationLogRecord(module = "温室管理", operation = "新增温室")
    @PreAuthorize("hasAuthority('farm:greenhouse:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody GreenhouseSaveRequest request) {
        return Result.success(greenhouseService.create(request));
    }

    @Operation(summary = "修改温室")
    @OperationLogRecord(module = "温室管理", operation = "修改温室")
    @PreAuthorize("hasAuthority('farm:greenhouse:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody GreenhouseSaveRequest request) {
        greenhouseService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除温室")
    @OperationLogRecord(module = "温室管理", operation = "删除温室")
    @PreAuthorize("hasAuthority('farm:greenhouse:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        greenhouseService.delete(id);
        return Result.success();
    }

    @Operation(summary = "启用或禁用温室")
    @OperationLogRecord(module = "温室管理", operation = "修改温室状态")
    @PreAuthorize("hasAuthority('farm:greenhouse:status')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody EnableStatusRequest request) {
        greenhouseService.updateStatus(id, request);
        return Result.success();
    }

    @Operation(summary = "查询农场下可用温室")
    @PreAuthorize("hasAuthority('farm:greenhouse:list')")
    @GetMapping("/list-by-farm/{farmId}")
    public Result<List<GreenhouseVO>> listByFarm(@PathVariable Long farmId) {
        return Result.success(greenhouseService.listByFarm(farmId));
    }
}
