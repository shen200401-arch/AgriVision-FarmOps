package com.lxy.agrivision.diagnosis.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiseaseCategoryPageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;
    private String diseaseType;
    private String severityLevel;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;
}
