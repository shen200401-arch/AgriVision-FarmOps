package com.lxy.agrivision.workorder.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkOrderProcessAction {
    CREATED("CREATED", "创建"),
    UPDATED("UPDATED", "修改"),
    ASSIGNED("ASSIGNED", "分派"),
    STARTED("STARTED", "开始处理"),
    COMPLETED("COMPLETED", "完成"),
    CANCELLED("CANCELLED", "取消");

    private final String code;
    private final String label;
}
