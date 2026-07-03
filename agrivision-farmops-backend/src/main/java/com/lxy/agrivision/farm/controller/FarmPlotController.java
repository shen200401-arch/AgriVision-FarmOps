package com.lxy.agrivision.farm.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.PlotPageQuery;
import com.lxy.agrivision.farm.dto.PlotSaveRequest;
import com.lxy.agrivision.farm.service.FarmPlotService;
import com.lxy.agrivision.farm.vo.PlotVO;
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

@Tag(name = "农场地块管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/farm/plots")
@RequiredArgsConstructor
public class FarmPlotController {

    private final FarmPlotService plotService;

    @Operation(summary = "分页查询地块")
    @PreAuthorize("hasAuthority('farm:plot:list')")
    @GetMapping("/page")
    public Result<PageResult<PlotVO>> page(@Valid PlotPageQuery query) {
        return Result.success(plotService.page(query));
    }

    @Operation(summary = "查询地块详情")
    @PreAuthorize("hasAuthority('farm:plot:list')")
    @GetMapping("/{id}")
    public Result<PlotVO> detail(@PathVariable Long id) {
        return Result.success(plotService.getDetail(id));
    }

    @Operation(summary = "新增地块")
    @OperationLogRecord(module = "地块管理", operation = "新增地块")
    @PreAuthorize("hasAuthority('farm:plot:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody PlotSaveRequest request) {
        return Result.success(plotService.create(request));
    }

    @Operation(summary = "修改地块")
    @OperationLogRecord(module = "地块管理", operation = "修改地块")
    @PreAuthorize("hasAuthority('farm:plot:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody PlotSaveRequest request) {
        plotService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除地块")
    @OperationLogRecord(module = "地块管理", operation = "删除地块")
    @PreAuthorize("hasAuthority('farm:plot:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        plotService.delete(id);
        return Result.success();
    }

    @Operation(summary = "启用或禁用地块")
    @OperationLogRecord(module = "地块管理", operation = "修改地块状态")
    @PreAuthorize("hasAuthority('farm:plot:status')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody EnableStatusRequest request) {
        plotService.updateStatus(id, request);
        return Result.success();
    }

    @Operation(summary = "查询温室下可用地块")
    @PreAuthorize("hasAuthority('farm:plot:list')")
    @GetMapping("/list-by-greenhouse/{greenhouseId}")
    public Result<List<PlotVO>> listByGreenhouse(@PathVariable Long greenhouseId) {
        return Result.success(plotService.listByGreenhouse(greenhouseId));
    }
}
