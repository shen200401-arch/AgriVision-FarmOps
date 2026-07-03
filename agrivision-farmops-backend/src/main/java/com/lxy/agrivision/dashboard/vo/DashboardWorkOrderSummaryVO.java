package com.lxy.agrivision.dashboard.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardWorkOrderSummaryVO {

    private Long totalCount;
    private Long todayCreatedCount;
    private Long pendingCount;
    private Long processingCount;
    private Long completedCount;
    private Long cancelledCount;
    private Long overdueCount;
}
