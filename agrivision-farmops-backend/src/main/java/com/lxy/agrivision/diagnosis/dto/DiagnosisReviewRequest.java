package com.lxy.agrivision.diagnosis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiagnosisReviewRequest {

    @NotBlank(message = "审核结果不能为空")
    private String reviewResult;

    @Positive(message = "修正病害类别 ID 必须大于 0")
    private Long correctedDiseaseId;

    private String correctedSeverity;

    @Size(max = 1000, message = "处理建议长度不能超过 1000")
    private String correctedSuggestion;

    @Size(max = 1000, message = "审核意见长度不能超过 1000")
    private String reviewComment;
}
