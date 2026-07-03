package com.lxy.agrivision.diagnosis.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("diagnosis_review")
public class DiagnosisReview extends BaseEntity {

    private Long recordId;
    private Long reviewerId;
    private String reviewResult;
    private Long correctedDiseaseId;
    private String correctedDiseaseName;
    private String correctedSeverity;
    private String correctedSuggestion;
    private String reviewComment;
    private LocalDateTime reviewTime;
}
