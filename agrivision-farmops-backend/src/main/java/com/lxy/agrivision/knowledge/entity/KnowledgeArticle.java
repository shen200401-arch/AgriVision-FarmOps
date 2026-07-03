package com.lxy.agrivision.knowledge.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("knowledge_article")
public class KnowledgeArticle extends BaseEntity {

    private String articleCode;
    private String title;
    private Long diseaseId;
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
}
