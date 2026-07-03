package com.lxy.agrivision.workorder.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderSuggestionVO {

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
    private String diseaseName;
    private String severity;
    private String sourceType;
    private String workType;
    private String priority;
    private LocalDateTime dueTime;
    private String title;
    private String description;
}
