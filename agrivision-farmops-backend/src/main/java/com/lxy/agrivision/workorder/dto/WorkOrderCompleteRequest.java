package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderCompleteRequest {

    @NotBlank(message = "处理结果不能为空")
    @Size(max = 1000, message = "处理结果不能超过 1000 个字符")
    private String result;

    @Size(max = 500, message = "补充说明不能超过 500 个字符")
    private String comment;
}
