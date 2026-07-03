package com.lxy.agrivision.farm.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FarmBasePageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status;

    private String province;
    private String city;
}
