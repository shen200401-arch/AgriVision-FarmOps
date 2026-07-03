package com.lxy.agrivision.farm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@TableName("farm_base")
public class FarmBase extends BaseEntity {

    private String farmName;
    private String farmCode;
    private String province;
    private String city;
    private String district;
    private String address;
    private String managerName;
    private String managerPhone;
    private BigDecimal areaMu;
    private String description;
    private Integer status;
}
