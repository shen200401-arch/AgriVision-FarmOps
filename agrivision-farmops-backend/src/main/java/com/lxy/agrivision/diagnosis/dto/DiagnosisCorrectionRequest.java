package com.lxy.agrivision.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiagnosisCorrectionRequest {

    @NotNull(message = "病害类别 ID 不能为空")
    @Positive(message = "病害类别 ID 必须大于 0")
    private Long diseaseId;

    @NotBlank(message = "严重程度不能为空")
    private String severity;

    @NotBlank(message = "处理建议不能为空")
    @Size(max = 1000, message = "处理建议长度不能超过 1000")
    private String suggestion;

    @Size(max = 1000, message = "修正说明长度不能超过 1000")
    private String comment;
}
