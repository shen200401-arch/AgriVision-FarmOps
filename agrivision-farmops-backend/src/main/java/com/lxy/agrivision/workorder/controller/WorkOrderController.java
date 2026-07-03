package com.lxy.agrivision.workorder.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.workorder.dto.WorkOrderAssignRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCancelRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCompleteRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderFromDiagnosisRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderPageQuery;
import com.lxy.agrivision.workorder.dto.WorkOrderSaveRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderStartRequest;
import com.lxy.agrivision.workorder.service.WorkOrderService;
import com.lxy.agrivision.workorder.vo.WorkOrderDetailVO;
import com.lxy.agrivision.workorder.vo.WorkOrderOptionsVO;
import com.lxy.agrivision.workorder.vo.WorkOrderSuggestionVO;
import com.lxy.agrivision.workorder.vo.WorkOrderVO;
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

@Tag(name = "农事工单管理")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/workorders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @Operation(summary = "分页查询农事工单")
    @PreAuthorize("hasAuthority('workorder:order:list')")
    @GetMapping("/page")
    public Result<PageResult<WorkOrderVO>> page(@Valid WorkOrderPageQuery query) {
        return Result.success(workOrderService.page(query));
    }

    @Operation(summary = "分页查询我的工单")
    @PreAuthorize("hasAuthority('workorder:order:list')")
    @GetMapping("/my/page")
    public Result<PageResult<WorkOrderVO>> myPage(@Valid WorkOrderPageQuery query) {
        return Result.success(workOrderService.myPage(query));
    }

    @Operation(summary = "查询农事工单字典选项")
    @PreAuthorize("hasAuthority('workorder:order:list')")
    @GetMapping("/options")
    public Result<WorkOrderOptionsVO> options() {
        return Result.success(workOrderService.options());
    }

    @Operation(summary = "生成诊断派单建议")
    @PreAuthorize("hasAuthority('workorder:order:add')")
    @GetMapping("/diagnosis/{diagnosisRecordId}/suggestion")
    public Result<WorkOrderSuggestionVO> diagnosisSuggestion(@PathVariable Long diagnosisRecordId) {
        return Result.success(workOrderService.getDiagnosisSuggestion(diagnosisRecordId));
    }

    @Operation(summary = "查询农事工单详情")
    @PreAuthorize("hasAuthority('workorder:order:list')")
    @GetMapping("/{id}")
    public Result<WorkOrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(workOrderService.getDetail(id));
    }

    @Operation(summary = "新增农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "新增农事工单")
    @PreAuthorize("hasAuthority('workorder:order:add')")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody WorkOrderSaveRequest request) {
        return Result.success(workOrderService.create(request));
    }

    @Operation(summary = "根据诊断记录生成农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "诊断派生工单")
    @PreAuthorize("hasAuthority('workorder:order:add')")
    @PostMapping("/diagnosis/{diagnosisRecordId}")
    public Result<Long> createFromDiagnosis(@PathVariable Long diagnosisRecordId,
                                            @Valid @RequestBody(required = false) WorkOrderFromDiagnosisRequest request) {
        return Result.success(workOrderService.createFromDiagnosis(diagnosisRecordId, request));
    }

    @Operation(summary = "修改农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "修改农事工单")
    @PreAuthorize("hasAuthority('workorder:order:edit')")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody WorkOrderSaveRequest request) {
        workOrderService.update(id, request);
        return Result.success();
    }

    @Operation(summary = "逻辑删除农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "删除农事工单")
    @PreAuthorize("hasAuthority('workorder:order:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        workOrderService.delete(id);
        return Result.success();
    }

    @Operation(summary = "分派农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "分派农事工单")
    @PreAuthorize("hasAuthority('workorder:order:assign')")
    @PutMapping("/{id}/assign")
    public Result<Void> assign(@PathVariable Long id, @Valid @RequestBody WorkOrderAssignRequest request) {
        workOrderService.assign(id, request);
        return Result.success();
    }

    @Operation(summary = "开始处理农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "开始处理农事工单")
    @PreAuthorize("hasAuthority('workorder:order:start')")
    @PutMapping("/{id}/start")
    public Result<Void> start(@PathVariable Long id,
                              @Valid @RequestBody(required = false) WorkOrderStartRequest request) {
        workOrderService.start(id, request);
        return Result.success();
    }

    @Operation(summary = "完成农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "完成农事工单")
    @PreAuthorize("hasAuthority('workorder:order:complete')")
    @PutMapping("/{id}/complete")
    public Result<Void> complete(@PathVariable Long id, @Valid @RequestBody WorkOrderCompleteRequest request) {
        workOrderService.complete(id, request);
        return Result.success();
    }

    @Operation(summary = "取消农事工单")
    @OperationLogRecord(module = "农事工单管理", operation = "取消农事工单")
    @PreAuthorize("hasAuthority('workorder:order:cancel')")
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id, @Valid @RequestBody WorkOrderCancelRequest request) {
        workOrderService.cancel(id, request);
        return Result.success();
    }
}
