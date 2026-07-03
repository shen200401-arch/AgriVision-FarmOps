package com.lxy.agrivision.workorder.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WorkOrderOptionsVO {

    private List<WorkOrderOptionVO> sourceTypes;
    private List<WorkOrderOptionVO> workTypes;
    private List<WorkOrderOptionVO> priorities;
    private List<WorkOrderOptionVO> statuses;
    private List<WorkOrderOptionVO> processActions;
}
