package com.lxy.agrivision.farm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PlotSaveRequest {

    @NotNull(message = "所属农场不能为空")
    @Positive(message = "所属农场 ID 必须大于 0")
    private Long farmId;

    @NotNull(message = "所属温室不能为空")
    @Positive(message = "所属温室 ID 必须大于 0")
    private Long greenhouseId;

    @NotBlank(message = "地块名称不能为空")
    @Size(max = 100, message = "地块名称长度不能超过 100")
    private String plotName;

    @NotBlank(message = "地块编码不能为空")
    @Pattern(regexp = "^[A-Z0-9][A-Z0-9_-]{1,49}$", message = "地块编码须为 2-50 位大写字母、数字、下划线或中划线")
    private String plotCode;

    @NotNull(message = "地块面积不能为空")
    @DecimalMin(value = "0.01", message = "地块面积必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "地块面积最多 8 位整数和 2 位小数")
    private BigDecimal areaMu;

    @Size(max = 50, message = "土壤类型长度不能超过 50")
    private String soilType;

    @Size(max = 50, message = "灌溉方式长度不能超过 50")
    private String irrigationType;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status = 1;

    @Size(max = 500, message = "描述长度不能超过 500")
    private String description;
}
