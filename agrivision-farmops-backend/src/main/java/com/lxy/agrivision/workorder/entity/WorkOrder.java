package com.lxy.agrivision.workorder.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("work_order")
public class WorkOrder extends BaseEntity {

    private String orderNo;
    private String title;
    private String sourceType;
    private Long diagnosisRecordId;
    private Long farmId;
    private Long greenhouseId;
    private Long plotId;
    private Long cropBatchId;
    private Long creatorId;
    private Long assigneeId;
    private String workType;
    private String priority;
    private String status;
    private LocalDateTime dueTime;
    private LocalDateTime completedTime;
    private String description;
    private String result;
    private String cancelReason;
}
