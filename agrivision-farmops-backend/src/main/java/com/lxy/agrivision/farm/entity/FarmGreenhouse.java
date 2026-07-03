package com.lxy.agrivision.farm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@TableName("farm_greenhouse")
public class FarmGreenhouse extends BaseEntity {

    private Long farmId;
    private String greenhouseName;
    private String greenhouseCode;
    private String greenhouseType;
    private BigDecimal areaMu;
    private String managerName;
    private Integer status;
    private String description;
}
