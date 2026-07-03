package com.lxy.agrivision.diagnosis.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DiagnosisReviewVO {

    private Long id;
    private Long reviewerId;
    private String reviewerName;
    private String reviewResult;
    private Long correctedDiseaseId;
    private String correctedDiseaseName;
    private String correctedSeverity;
    private String correctedSuggestion;
    private String reviewComment;
    private LocalDateTime reviewTime;
}
