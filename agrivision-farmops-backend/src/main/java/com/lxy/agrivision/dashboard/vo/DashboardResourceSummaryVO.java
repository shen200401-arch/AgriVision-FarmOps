package com.lxy.agrivision.dashboard.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class DashboardResourceSummaryVO {

    private Long farmCount;
    private Long activeFarmCount;
    private Long greenhouseCount;
    private Long plotCount;
    private Long cropBatchCount;
    private Long activeCropBatchCount;
    private BigDecimal totalAreaMu;
}
