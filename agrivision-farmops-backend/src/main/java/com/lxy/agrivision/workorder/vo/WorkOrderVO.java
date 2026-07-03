package com.lxy.agrivision.workorder.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderVO {

    private Long id;
    private String orderNo;
    private String title;
    private String sourceType;
    private Long diagnosisRecordId;
    private String diagnosisRecordNo;
    private Long farmId;
    private String farmName;
    private Long greenhouseId;
    private String greenhouseName;
    private Long plotId;
    private String plotName;
    private Long cropBatchId;
    private String batchCode;
    private Long creatorId;
    private String creatorName;
    private Long assigneeId;
    private String assigneeName;
    private String workType;
    private String priority;
    private String status;
    private LocalDateTime dueTime;
    private LocalDateTime completedTime;
    private String description;
    private String result;
    private String cancelReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
