package com.lxy.agrivision.diagnosis.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiagnosisUploadRequest {

    @NotNull(message = "农场 ID 不能为空")
    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @NotNull(message = "温室 ID 不能为空")
    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @NotNull(message = "地块 ID 不能为空")
    @Positive(message = "地块 ID 必须大于 0")
    private Long plotId;

    @Positive(message = "作物批次 ID 必须大于 0")
    private Long cropBatchId;

    @Size(max = 500, message = "备注长度不能超过 500")
    private String remark;
}
