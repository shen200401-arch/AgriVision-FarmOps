package com.lxy.agrivision.diagnosis.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiseaseCategorySaveRequest {

    @NotBlank(message = "病害名称不能为空")
    @Size(max = 100, message = "病害名称长度不能超过 100")
    private String diseaseName;

    @NotBlank(message = "病害编码不能为空")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]{1,49}$", message = "病害编码须为 2-50 位大写字母、数字或下划线")
    private String diseaseCode;

    @NotBlank(message = "病害类型不能为空")
    @Pattern(regexp = "^(FUNGAL|BACTERIAL|VIRAL|HEALTHY|OTHER)$",
            message = "病害类型仅支持 FUNGAL、BACTERIAL、VIRAL、HEALTHY、OTHER")
    private String diseaseType;

    @Size(max = 1000, message = "症状描述长度不能超过 1000")
    private String symptomDescription;

    @Size(max = 1000, message = "防治建议长度不能超过 1000")
    private String preventionAdvice;

    @NotBlank(message = "默认严重程度不能为空")
    private String severityLevel;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status = 1;

    private Integer sortOrder = 0;
}
