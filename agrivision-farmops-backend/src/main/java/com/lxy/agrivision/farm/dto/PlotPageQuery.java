package com.lxy.agrivision.farm.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlotPageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;

    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    private String soilType;
    private String irrigationType;
}
