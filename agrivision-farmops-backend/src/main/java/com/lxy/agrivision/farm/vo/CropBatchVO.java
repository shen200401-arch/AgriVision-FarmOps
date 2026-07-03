package com.lxy.agrivision.farm.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class CropBatchVO {

    private Long id;
    private Long farmId;
    private String farmName;
    private Long greenhouseId;
    private String greenhouseName;
    private Long plotId;
    private String plotName;
    private String cropName;
    private String variety;
    private String batchCode;
    private LocalDate plantingDate;
    private LocalDate expectedHarvestDate;
    private String growthStage;
    private String status;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
