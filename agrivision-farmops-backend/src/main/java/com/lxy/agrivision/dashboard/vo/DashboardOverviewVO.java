package com.lxy.agrivision.dashboard.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DashboardOverviewVO {

    private DashboardResourceSummaryVO resources;
    private DashboardDiagnosisSummaryVO diagnosis;
    private DashboardWorkOrderSummaryVO workOrders;
    private List<DashboardChartItemVO> diagnosisTrend;
    private List<DashboardChartItemVO> workOrderTrend;
    private List<DashboardChartItemVO> diseaseDistribution;
    private List<DashboardChartItemVO> severityDistribution;
    private List<DashboardChartItemVO> workOrderStatusDistribution;
    private List<DashboardChartItemVO> priorityDistribution;
    private List<DashboardTodoWorkOrderVO> todoWorkOrders;
}
