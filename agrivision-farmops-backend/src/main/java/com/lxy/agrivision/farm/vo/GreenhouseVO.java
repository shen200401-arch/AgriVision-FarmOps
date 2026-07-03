package com.lxy.agrivision.farm.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class GreenhouseVO {

    private Long id;
    private Long farmId;
    private String farmName;
    private String greenhouseName;
    private String greenhouseCode;
    private String greenhouseType;
    private BigDecimal areaMu;
    private String managerName;
    private Integer status;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
