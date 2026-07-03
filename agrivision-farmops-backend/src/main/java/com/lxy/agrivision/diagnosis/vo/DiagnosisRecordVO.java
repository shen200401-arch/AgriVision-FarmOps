package com.lxy.agrivision.diagnosis.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class DiagnosisRecordVO {

    private Long id;
    private String recordNo;
    private Long farmId;
    private String farmName;
    private Long greenhouseId;
    private String greenhouseName;
    private Long plotId;
    private String plotName;
    private Long cropBatchId;
    private String batchCode;
    private Long uploaderId;
    private String uploaderName;
    private Long aiDiseaseId;
    private String aiDiseaseName;
    private BigDecimal aiConfidence;
    private String aiSeverity;
    private String aiSuggestion;
    private Long finalDiseaseId;
    private String finalDiseaseName;
    private String finalSeverity;
    private String finalSuggestion;
    private String status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
