package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WorkOrderAssignRequest {

    @NotNull(message = "负责人不能为空")
    @Positive(message = "负责人 ID 必须大于 0")
    private Long assigneeId;

    @Size(max = 500, message = "分派说明不能超过 500 个字符")
    private String comment;
}
