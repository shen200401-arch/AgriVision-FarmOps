package com.lxy.agrivision.farm.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@TableName("crop_batch")
public class CropBatch extends BaseEntity {

    private Long farmId;
    private Long greenhouseId;
    private Long plotId;
    private String cropName;
    private String variety;
    private String batchCode;
    private LocalDate plantingDate;
    private LocalDate expectedHarvestDate;
    private String growthStage;
    private String status;
    private String description;
}
