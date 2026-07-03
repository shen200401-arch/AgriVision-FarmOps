package com.lxy.agrivision.farm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@TableName("farm_plot")
public class FarmPlot extends BaseEntity {

    private Long farmId;
    private Long greenhouseId;
    private String plotName;
    private String plotCode;
    private BigDecimal areaMu;
    private String soilType;
    private String irrigationType;
    private Integer status;
    private String description;
}
