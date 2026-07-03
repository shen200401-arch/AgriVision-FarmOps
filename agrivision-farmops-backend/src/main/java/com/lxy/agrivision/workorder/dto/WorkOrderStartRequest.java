package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderStartRequest {

    @Size(max = 500, message = "处理说明不能超过 500 个字符")
    private String comment;
}
