package com.lxy.agrivision.farm.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CropBatchStatusRequest {

    @NotBlank(message = "批次状态不能为空")
    private String status;
}
