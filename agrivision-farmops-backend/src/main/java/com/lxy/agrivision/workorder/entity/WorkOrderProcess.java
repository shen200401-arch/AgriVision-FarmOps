package com.lxy.agrivision.workorder.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.lxy.agrivision.common.entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@TableName("work_order_process")
public class WorkOrderProcess extends BaseEntity {

    private Long workOrderId;
    private Long operatorId;
    private String actionType;
    private String fromStatus;
    private String toStatus;
    private String processContent;
}
