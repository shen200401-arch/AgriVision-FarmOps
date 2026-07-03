package com.lxy.agrivision.diagnosis.controller;

import com.lxy.agrivision.common.annotation.OperationLogRecord;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.diagnosis.dto.DiagnosisCorrectionRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisRecordPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiagnosisReviewRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisUploadRequest;
import com.lxy.agrivision.diagnosis.service.DiagnosisRecordService;
import com.lxy.agrivision.diagnosis.vo.DiagnosisDetailVO;
import com.lxy.agrivision.diagnosis.vo.DiagnosisRecordVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "病害图片与 AI 诊断")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/diagnosis/records")
@RequiredArgsConstructor
public class DiagnosisRecordController {

    private final DiagnosisRecordService diagnosisRecordService;

    @Operation(summary = "上传病害图片并创建 AI 诊断",
            description = "使用 multipart/form-data；request 为 application/json，files 为 1-5 张图片")
    @OperationLogRecord(module = "AI诊断管理", operation = "上传图片并执行AI诊断")
    @PreAuthorize("hasAuthority('diagnosis:record:upload')")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Long> upload(
            @Parameter(description = "诊断区域与备注 JSON", required = true)
            @Valid @RequestPart("request") DiagnosisUploadRequest request,
            @Parameter(description = "1-5 张 jpg、jpeg、png 或 webp 图片", required = true)
            @RequestPart("files") List<MultipartFile> files) {
        return Result.success(diagnosisRecordService.uploadAndDiagnose(request, files));
    }

    @Operation(summary = "分页查询诊断记录")
    @PreAuthorize("hasAuthority('diagnosis:record:list')")
    @GetMapping("/page")
    public Result<PageResult<DiagnosisRecordVO>> page(@Valid DiagnosisRecordPageQuery query) {
        return Result.success(diagnosisRecordService.page(query));
    }

    @Operation(summary = "查询诊断详情")
    @PreAuthorize("hasAuthority('diagnosis:record:list')")
    @GetMapping("/{id}")
    public Result<DiagnosisDetailVO> detail(@PathVariable Long id) {
        return Result.success(diagnosisRecordService.getDetail(id));
    }

    @Operation(summary = "逻辑删除诊断记录")
    @OperationLogRecord(module = "AI诊断管理", operation = "删除诊断记录")
    @PreAuthorize("hasAuthority('diagnosis:record:delete')")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        diagnosisRecordService.delete(id);
        return Result.success();
    }

    @Operation(summary = "专家审核诊断记录")
    @OperationLogRecord(module = "AI诊断管理", operation = "专家审核诊断")
    @PreAuthorize("hasAuthority('diagnosis:record:review')")
    @PutMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id,
                               @Valid @org.springframework.web.bind.annotation.RequestBody DiagnosisReviewRequest request) {
        diagnosisRecordService.review(id, request);
        return Result.success();
    }

    @Operation(summary = "人工修正诊断结果")
    @OperationLogRecord(module = "AI诊断管理", operation = "人工修正诊断")
    @PreAuthorize("hasAuthority('diagnosis:record:correct')")
    @PutMapping("/{id}/correct")
    public Result<Void> correct(@PathVariable Long id,
                                @Valid @org.springframework.web.bind.annotation.RequestBody DiagnosisCorrectionRequest request) {
        diagnosisRecordService.correct(id, request);
        return Result.success();
    }
}
