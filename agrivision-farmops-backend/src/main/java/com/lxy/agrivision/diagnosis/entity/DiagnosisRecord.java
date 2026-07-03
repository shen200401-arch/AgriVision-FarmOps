package com.lxy.agrivision.diagnosis.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@TableName("diagnosis_record")
public class DiagnosisRecord extends BaseEntity {

    private String recordNo;
    private Long farmId;
    private Long greenhouseId;
    private Long plotId;
    private Long cropBatchId;
    private Long uploaderId;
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
}
