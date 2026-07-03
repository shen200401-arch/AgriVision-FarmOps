package com.lxy.agrivision.workorder.dto;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderSaveRequest {

    @Size(min = 2, max = 120, message = "工单标题长度必须在 2 到 120 个字符之间")
    private String title;

    private String sourceType;

    @Positive(message = "诊断记录 ID 必须大于 0")
    private Long diagnosisRecordId;

    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @Positive(message = "地块 ID 必须大于 0")
    private Long plotId;

    @Positive(message = "作物批次 ID 必须大于 0")
    private Long cropBatchId;

    @Positive(message = "负责人 ID 必须大于 0")
    private Long assigneeId;

    private String workType;
    private String priority;
    private LocalDateTime dueTime;

    @Size(min = 2, max = 1000, message = "任务说明长度必须在 2 到 1000 个字符之间")
    private String description;
}
