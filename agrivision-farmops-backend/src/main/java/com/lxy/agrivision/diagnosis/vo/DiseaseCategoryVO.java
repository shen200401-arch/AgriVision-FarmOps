package com.lxy.agrivision.diagnosis.vo;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DiseaseCategoryVO {

    private Long id;
    private String diseaseName;
    private String diseaseCode;
    private String diseaseType;
    private String symptomDescription;
    private String preventionAdvice;
    private String severityLevel;
    private Integer status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
