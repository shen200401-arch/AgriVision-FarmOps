package com.lxy.agrivision.diagnosis.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("disease_category")
public class DiseaseCategory extends BaseEntity {

    private String diseaseName;
    private String diseaseCode;
    private String diseaseType;
    private String symptomDescription;
    private String preventionAdvice;
    private String severityLevel;
    private Integer status;
    private Integer sortOrder;
}
