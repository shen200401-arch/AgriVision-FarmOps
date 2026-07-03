package com.lxy.agrivision.dashboard.service.impl;

import com.lxy.agrivision.dashboard.mapper.DashboardMapper;
import com.lxy.agrivision.dashboard.service.DashboardService;
import com.lxy.agrivision.dashboard.vo.DashboardChartItemVO;
import com.lxy.agrivision.dashboard.vo.DashboardDiagnosisSummaryVO;
import com.lxy.agrivision.dashboard.vo.DashboardOverviewVO;
import com.lxy.agrivision.dashboard.vo.DashboardResourceSummaryVO;
import com.lxy.agrivision.dashboard.vo.DashboardWorkOrderSummaryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final DashboardMapper dashboardMapper;

    @Override
    public DashboardOverviewVO getOverview() {
        DashboardOverviewVO overview = new DashboardOverviewVO();
        overview.setResources(normalize(dashboardMapper.selectResourceSummary()));
        overview.setDiagnosis(normalize(dashboardMapper.selectDiagnosisSummary()));
        overview.setWorkOrders(normalize(dashboardMapper.selectWorkOrderSummary()));
        overview.setDiagnosisTrend(fillLastSevenDays(dashboardMapper.selectDiagnosisTrend()));
        overview.setWorkOrderTrend(fillLastSevenDays(dashboardMapper.selectWorkOrderTrend()));
        overview.setDiseaseDistribution(dashboardMapper.selectDiseaseDistribution());
        overview.setSeverityDistribution(dashboardMapper.selectSeverityDistribution());
        overview.setWorkOrderStatusDistribution(dashboardMapper.selectWorkOrderStatusDistribution());
        overview.setPriorityDistribution(dashboardMapper.selectPriorityDistribution());
        overview.setTodoWorkOrders(dashboardMapper.selectTodoWorkOrders());
        return overview;
    }

    private DashboardResourceSummaryVO normalize(DashboardResourceSummaryVO summary) {
        DashboardResourceSummaryVO target = summary == null ? new DashboardResourceSummaryVO() : summary;
        target.setFarmCount(zeroIfNull(target.getFarmCount()));
        target.setActiveFarmCount(zeroIfNull(target.getActiveFarmCount()));
        target.setGreenhouseCount(zeroIfNull(target.getGreenhouseCount()));
        target.setPlotCount(zeroIfNull(target.getPlotCount()));
        target.setCropBatchCount(zeroIfNull(target.getCropBatchCount()));
        target.setActiveCropBatchCount(zeroIfNull(target.getActiveCropBatchCount()));
        target.setTotalAreaMu(target.getTotalAreaMu() == null ? BigDecimal.ZERO : target.getTotalAreaMu());
        return target;
    }

    private DashboardDiagnosisSummaryVO normalize(DashboardDiagnosisSummaryVO summary) {
        DashboardDiagnosisSummaryVO target = summary == null ? new DashboardDiagnosisSummaryVO() : summary;
        target.setTotalCount(zeroIfNull(target.getTotalCount()));
        target.setTodayCount(zeroIfNull(target.getTodayCount()));
        target.setPendingReviewCount(zeroIfNull(target.getPendingReviewCount()));
        target.setHighRiskCount(zeroIfNull(target.getHighRiskCount()));
        target.setPassedCount(zeroIfNull(target.getPassedCount()));
        target.setRejectedCount(zeroIfNull(target.getRejectedCount()));
        return target;
    }

    private DashboardWorkOrderSummaryVO normalize(DashboardWorkOrderSummaryVO summary) {
        DashboardWorkOrderSummaryVO target = summary == null ? new DashboardWorkOrderSummaryVO() : summary;
        target.setTotalCount(zeroIfNull(target.getTotalCount()));
        target.setTodayCreatedCount(zeroIfNull(target.getTodayCreatedCount()));
        target.setPendingCount(zeroIfNull(target.getPendingCount()));
        target.setProcessingCount(zeroIfNull(target.getProcessingCount()));
        target.setCompletedCount(zeroIfNull(target.getCompletedCount()));
        target.setCancelledCount(zeroIfNull(target.getCancelledCount()));
        target.setOverdueCount(zeroIfNull(target.getOverdueCount()));
        return target;
    }

    private List<DashboardChartItemVO> fillLastSevenDays(List<DashboardChartItemVO> source) {
        Map<String, DashboardChartItemVO> valueMap = source.stream()
                .collect(Collectors.toMap(DashboardChartItemVO::getLabel, Function.identity(), (first, second) -> first));
        LocalDate today = LocalDate.now();
        return IntStream.rangeClosed(0, 6)
                .mapToObj(index -> {
                    String label = today.minusDays(6L - index).toString();
                    DashboardChartItemVO item = new DashboardChartItemVO();
                    item.setLabel(label);
                    item.setValue(valueMap.containsKey(label) ? zeroIfNull(valueMap.get(label).getValue()) : 0L);
                    return item;
                })
                .toList();
    }

    private Long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }
}
