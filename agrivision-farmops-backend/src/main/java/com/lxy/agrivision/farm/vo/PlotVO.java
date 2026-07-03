package com.lxy.agrivision.farm.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PlotVO {

    private Long id;
    private Long farmId;
    private String farmName;
    private Long greenhouseId;
    private String greenhouseName;
    private String plotName;
    private String plotCode;
    private BigDecimal areaMu;
    private String soilType;
    private String irrigationType;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
