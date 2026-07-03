package com.lxy.agrivision.farm.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CropBatchPageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;

    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @Positive(message = "地块 ID 必须大于 0")
    private Long plotId;

    private String growthStage;
    private String status;
}
