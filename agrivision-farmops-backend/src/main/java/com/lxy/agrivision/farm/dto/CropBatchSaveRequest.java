package com.lxy.agrivision.farm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CropBatchSaveRequest {

    @NotNull(message = "所属农场不能为空")
    @Positive(message = "所属农场 ID 必须大于 0")
    private Long farmId;

    @NotNull(message = "所属温室不能为空")
    @Positive(message = "所属温室 ID 必须大于 0")
    private Long greenhouseId;

    @NotNull(message = "所属地块不能为空")
    @Positive(message = "所属地块 ID 必须大于 0")
    private Long plotId;

    @NotBlank(message = "作物名称不能为空")
    @Size(max = 50, message = "作物名称长度不能超过 50")
    private String cropName;

    @NotBlank(message = "品种不能为空")
    @Size(max = 100, message = "品种长度不能超过 100")
    private String variety;

    @NotBlank(message = "批次编码不能为空")
    @Pattern(regexp = "^[A-Z0-9][A-Z0-9_-]{1,49}$", message = "批次编码须为 2-50 位大写字母、数字、下划线或中划线")
    private String batchCode;

    @NotNull(message = "种植日期不能为空")
    private LocalDate plantingDate;

    @NotNull(message = "预计采收日期不能为空")
    private LocalDate expectedHarvestDate;

    @NotBlank(message = "生育阶段不能为空")
    private String growthStage;

    @NotBlank(message = "批次状态不能为空")
    private String status = "PLANNED";

    @Size(max = 500, message = "描述长度不能超过 500")
    private String description;
}
