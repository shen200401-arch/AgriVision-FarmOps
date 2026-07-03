package com.lxy.agrivision.farm.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.farm.dto.CropBatchPageQuery;
import com.lxy.agrivision.farm.dto.CropBatchSaveRequest;
import com.lxy.agrivision.farm.dto.CropBatchStatusRequest;
import com.lxy.agrivision.farm.service.CropBatchService;
import com.lxy.agrivision.farm.vo.CropBatchVO;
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

@Tag(name = "作物批次管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/farm/crop-batches")
@RequiredArgsConstructor
public class CropBatchController {

    private final CropBatchService cropBatchService;

    @Operation(summary = "分页查询作物批次")
    @PreAuthorize("hasAuthority('farm:crop-batch:list')")
    @GetMapping("/page")
    public Result<PageResult<CropBatchVO>> page(@Valid CropBatchPageQuery query) {
        return Result.success(cropBatchService.page(query));
    }

    @Operation(summary = "查询作物批次详情")
    @PreAuthorize("hasAuthority('farm:crop-batch:list')")
    @GetMapping("/{id}")
    public Result<CropBatchVO> detail(@PathVariable Long id) {
        return Result.success(cropBatchService.getDetail(id));
    }

    @Operation(summary = "新增作物批次")
    @OperationLogRecord(module = "作物批次管理", operation = "新增作物批次")
    @PreAuthorize("hasAuthority('farm:crop-batch:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody CropBatchSaveRequest request) {
        return Result.success(cropBatchService.create(request));
    }

    @Operation(summary = "修改作物批次")
    @OperationLogRecord(module = "作物批次管理", operation = "修改作物批次")
    @PreAuthorize("hasAuthority('farm:crop-batch:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody CropBatchSaveRequest request) {
        cropBatchService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除作物批次")
    @OperationLogRecord(module = "作物批次管理", operation = "删除作物批次")
    @PreAuthorize("hasAuthority('farm:crop-batch:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        cropBatchService.delete(id);
        return Result.success();
    }

    @Operation(summary = "修改作物批次状态")
    @OperationLogRecord(module = "作物批次管理", operation = "修改作物批次状态")
    @PreAuthorize("hasAuthority('farm:crop-batch:status')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody CropBatchStatusRequest request) {
        cropBatchService.updateStatus(id, request);
        return Result.success();
    }

    @Operation(summary = "查询地块下作物批次")
    @PreAuthorize("hasAuthority('farm:crop-batch:list')")
    @GetMapping("/list-by-plot/{plotId}")
    public Result<List<CropBatchVO>> listByPlot(@PathVariable Long plotId) {
        return Result.success(cropBatchService.listByPlot(plotId));
    }
}
