package com.lxy.agrivision.diagnosis.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategoryPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategorySaveRequest;
import com.lxy.agrivision.diagnosis.dto.DiseaseStatusRequest;
import com.lxy.agrivision.diagnosis.service.DiseaseCategoryService;
import com.lxy.agrivision.diagnosis.vo.DiseaseCategoryVO;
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

@Tag(name = "病害类别管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/diagnosis/diseases")
@RequiredArgsConstructor
public class DiseaseCategoryController {

    private final DiseaseCategoryService diseaseCategoryService;

    @Operation(summary = "分页查询病害类别")
    @PreAuthorize("hasAuthority('diagnosis:disease:list')")
    @GetMapping("/page")
    public Result<PageResult<DiseaseCategoryVO>> page(@Valid DiseaseCategoryPageQuery query) {
        return Result.success(diseaseCategoryService.page(query));
    }

    @Operation(summary = "查询病害类别详情")
    @PreAuthorize("hasAuthority('diagnosis:disease:list')")
    @GetMapping("/{id}")
    public Result<DiseaseCategoryVO> detail(@PathVariable Long id) {
        return Result.success(diseaseCategoryService.getDetail(id));
    }

    @Operation(summary = "新增病害类别")
    @OperationLogRecord(module = "病害类别管理", operation = "新增病害类别")
    @PreAuthorize("hasAuthority('diagnosis:disease:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody DiseaseCategorySaveRequest request) {
        return Result.success(diseaseCategoryService.create(request));
    }

    @Operation(summary = "修改病害类别")
    @OperationLogRecord(module = "病害类别管理", operation = "修改病害类别")
    @PreAuthorize("hasAuthority('diagnosis:disease:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody DiseaseCategorySaveRequest request) {
        diseaseCategoryService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除病害类别")
    @OperationLogRecord(module = "病害类别管理", operation = "删除病害类别")
    @PreAuthorize("hasAuthority('diagnosis:disease:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        diseaseCategoryService.delete(id);
        return Result.success();
    }

    @Operation(summary = "启用或禁用病害类别")
    @OperationLogRecord(module = "病害类别管理", operation = "修改病害类别状态")
    @PreAuthorize("hasAuthority('diagnosis:disease:status')")
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id,
                                     @Valid @RequestBody DiseaseStatusRequest request) {
        diseaseCategoryService.updateStatus(id, request);
        return Result.success();
    }

    @Operation(summary = "查询启用的病害类别")
    @PreAuthorize("hasAuthority('diagnosis:disease:list')")
    @GetMapping("/enabled")
    public Result<List<DiseaseCategoryVO>> enabled() {
        return Result.success(diseaseCategoryService.listEnabled());
    }
}
