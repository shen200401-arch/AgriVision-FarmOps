package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderFromDiagnosisRequest {

    @Size(max = 120, message = "工单标题不能超过 120 个字符")
    private String title;

    @Positive(message = "负责人 ID 必须大于 0")
    private Long assigneeId;

    private String workType;

    private String priority;

    private LocalDateTime dueTime;

    @Size(max = 1000, message = "任务说明不能超过 1000 个字符")
    private String description;
}
