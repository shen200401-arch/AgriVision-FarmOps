package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderCancelRequest {

    @NotBlank(message = "取消原因不能为空")
    @Size(max = 500, message = "取消原因不能超过 500 个字符")
    private String reason;
}
