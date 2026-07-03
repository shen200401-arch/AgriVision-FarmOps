package com.lxy.agrivision.workorder.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderProcessVO {

    private Long id;
    private Long workOrderId;
    private Long operatorId;
    private String operatorName;
    private String actionType;
    private String fromStatus;
    private String toStatus;
    private String processContent;
    private LocalDateTime createTime;
}
