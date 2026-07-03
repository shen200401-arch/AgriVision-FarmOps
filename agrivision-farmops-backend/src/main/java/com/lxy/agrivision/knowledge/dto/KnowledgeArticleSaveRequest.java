package com.lxy.agrivision.knowledge.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class KnowledgeArticleSaveRequest {

    @NotBlank(message = "文章编码不能为空")
    @Size(max = 50, message = "文章编码不能超过 50 个字符")
    private String articleCode;

    @NotBlank(message = "文章标题不能为空")
    @Size(max = 160, message = "文章标题不能超过 160 个字符")
    private String title;

    @NotNull(message = "关联病害不能为空")
    private Long diseaseId;

    @NotBlank(message = "作物名称不能为空")
    @Size(max = 50, message = "作物名称不能超过 50 个字符")
    private String cropName;

    @NotBlank(message = "适用生育阶段不能为空")
    private String applicableStage;

    @NotBlank(message = "严重程度不能为空")
    private String severityLevel;

    @NotBlank(message = "资料来源类型不能为空")
    private String sourceType;

    @NotBlank(message = "发布状态不能为空")
    private String publishStatus;

    @NotBlank(message = "摘要不能为空")
    @Size(max = 500, message = "摘要不能超过 500 个字符")
    private String summary;

    @Size(max = 300, message = "症状关键词不能超过 300 个字符")
    private String symptomKeywords;

    @Size(max = 1000, message = "成因分析不能超过 1000 个字符")
    private String causeAnalysis;

    @NotBlank(message = "预防措施不能为空")
    @Size(max = 1500, message = "预防措施不能超过 1500 个字符")
    private String preventionMeasures;

    @NotBlank(message = "处置方案不能为空")
    @Size(max = 1500, message = "处置方案不能超过 1500 个字符")
    private String treatmentPlan;

    @Size(max = 1000, message = "用药建议不能超过 1000 个字符")
    private String medicationAdvice;

    @Size(max = 1000, message = "农艺建议不能超过 1000 个字符")
    private String farmingAdvice;

    @Size(max = 200, message = "参考来源不能超过 200 个字符")
    private String referenceSource;

    @Size(max = 300, message = "来源链接不能超过 300 个字符")
    private String sourceUrl;

    @Size(max = 60, message = "作者名称不能超过 60 个字符")
    private String authorName;

    private Integer sortOrder = 0;
}
