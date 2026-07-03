package com.lxy.agrivision.workorder.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WorkOrderDetailVO extends WorkOrderVO {

    private List<WorkOrderProcessVO> processes;
}
