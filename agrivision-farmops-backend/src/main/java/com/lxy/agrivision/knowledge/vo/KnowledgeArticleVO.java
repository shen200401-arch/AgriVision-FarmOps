package com.lxy.agrivision.knowledge.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class KnowledgeArticleVO {

    private Long id;
    private String articleCode;
    private String title;
    private Long diseaseId;
    private String diseaseName;
    private String diseaseCode;
    private String diseaseType;
    private String cropName;
    private String applicableStage;
    private String severityLevel;
    private String sourceType;
    private String publishStatus;
    private String summary;
    private String symptomKeywords;
    private String causeAnalysis;
    private String preventionMeasures;
    private String treatmentPlan;
    private String medicationAdvice;
    private String farmingAdvice;
    private String referenceSource;
    private String sourceUrl;
    private String authorName;
    private Integer sortOrder;
    private Long viewCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
