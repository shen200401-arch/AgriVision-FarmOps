package com.lxy.agrivision.farm.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FarmBaseSaveRequest {

    @NotBlank(message = "农场名称不能为空")
    @Size(max = 100, message = "农场名称长度不能超过 100")
    private String farmName;

    @NotBlank(message = "农场编码不能为空")
    @Pattern(regexp = "^[A-Z0-9][A-Z0-9_-]{1,49}$", message = "农场编码须为 2-50 位大写字母、数字、下划线或中划线")
    private String farmCode;

    @Size(max = 50, message = "省份长度不能超过 50")
    private String province;

    @Size(max = 50, message = "城市长度不能超过 50")
    private String city;

    @Size(max = 50, message = "区县长度不能超过 50")
    private String district;

    @Size(max = 255, message = "详细地址长度不能超过 255")
    private String address;

    @Size(max = 50, message = "负责人姓名长度不能超过 50")
    private String managerName;

    @Pattern(regexp = "^$|^[0-9+\\-]{6,20}$", message = "负责人电话格式不正确")
    private String managerPhone;

    @NotNull(message = "农场面积不能为空")
    @DecimalMin(value = "0.01", message = "农场面积必须大于 0")
    @Digits(integer = 8, fraction = 2, message = "农场面积最多 8 位整数和 2 位小数")
    private BigDecimal areaMu;

    @Size(max = 500, message = "描述长度不能超过 500")
    private String description;

    @NotNull(message = "状态不能为空")
    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status = 1;
}
