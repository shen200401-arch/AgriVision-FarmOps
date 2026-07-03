package com.lxy.agrivision.knowledge.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KnowledgeArticlePageQuery {

    @Min(value = 1, message = "页码不能小于 1")
    private long pageNum = 1;

    @Min(value = 1, message = "每页条数不能小于 1")
    @Max(value = 100, message = "每页条数不能超过 100")
    private long pageSize = 10;

    private String keyword;
    private Long diseaseId;
    private String cropName;
    private String applicableStage;
    private String severityLevel;
    private String sourceType;
    private String publishStatus;
}
