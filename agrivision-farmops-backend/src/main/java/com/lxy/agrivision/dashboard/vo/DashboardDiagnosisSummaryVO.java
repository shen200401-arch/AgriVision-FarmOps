package com.lxy.agrivision.dashboard.vo;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardDiagnosisSummaryVO {

    private Long totalCount;
    private Long todayCount;
    private Long pendingReviewCount;
    private Long highRiskCount;
    private Long passedCount;
    private Long rejectedCount;
}
