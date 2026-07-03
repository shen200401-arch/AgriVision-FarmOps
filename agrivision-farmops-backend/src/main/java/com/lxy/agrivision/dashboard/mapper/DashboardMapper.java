package com.lxy.agrivision.dashboard.mapper;

import com.lxy.agrivision.dashboard.vo.DashboardChartItemVO;
import com.lxy.agrivision.dashboard.vo.DashboardDiagnosisSummaryVO;
import com.lxy.agrivision.dashboard.vo.DashboardResourceSummaryVO;
import com.lxy.agrivision.dashboard.vo.DashboardTodoWorkOrderVO;
import com.lxy.agrivision.dashboard.vo.DashboardWorkOrderSummaryVO;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DashboardMapper {

    @Select("""
            SELECT
                (SELECT COUNT(*) FROM farm_base WHERE deleted = 0) AS farmCount,
                (SELECT COUNT(*) FROM farm_base WHERE deleted = 0 AND status = 1) AS activeFarmCount,
                (SELECT COUNT(*) FROM farm_greenhouse WHERE deleted = 0) AS greenhouseCount,
                (SELECT COUNT(*) FROM farm_plot WHERE deleted = 0) AS plotCount,
                (SELECT COUNT(*) FROM crop_batch WHERE deleted = 0) AS cropBatchCount,
                (SELECT COUNT(*) FROM crop_batch WHERE deleted = 0 AND status IN ('PLANNED', 'GROWING')) AS activeCropBatchCount,
                (SELECT COALESCE(SUM(area_mu), 0) FROM farm_base WHERE deleted = 0) AS totalAreaMu
            """)
    DashboardResourceSummaryVO selectResourceSummary();

    @Select("""
            SELECT
                COUNT(*) AS totalCount,
                SUM(CASE WHEN DATE(create_time) = CURRENT_DATE THEN 1 ELSE 0 END) AS todayCount,
                SUM(CASE WHEN status = 'REVIEW_PENDING' THEN 1 ELSE 0 END) AS pendingReviewCount,
                SUM(CASE WHEN COALESCE(final_severity, ai_severity) IN ('HIGH', 'CRITICAL') THEN 1 ELSE 0 END) AS highRiskCount,
                SUM(CASE WHEN status = 'REVIEW_PASSED' THEN 1 ELSE 0 END) AS passedCount,
                SUM(CASE WHEN status = 'REVIEW_REJECTED' THEN 1 ELSE 0 END) AS rejectedCount
            FROM diagnosis_record
            WHERE deleted = 0
            """)
    DashboardDiagnosisSummaryVO selectDiagnosisSummary();

    @Select("""
            SELECT
                COUNT(*) AS totalCount,
                SUM(CASE WHEN DATE(create_time) = CURRENT_DATE THEN 1 ELSE 0 END) AS todayCreatedCount,
                SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pendingCount,
                SUM(CASE WHEN status = 'PROCESSING' THEN 1 ELSE 0 END) AS processingCount,
                SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completedCount,
                SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelledCount,
                SUM(CASE WHEN status IN ('PENDING', 'PROCESSING') AND due_time IS NOT NULL AND due_time < NOW() THEN 1 ELSE 0 END) AS overdueCount
            FROM work_order
            WHERE deleted = 0
            """)
    DashboardWorkOrderSummaryVO selectWorkOrderSummary();

    @Select("""
            SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS label, COUNT(*) AS value
            FROM diagnosis_record
            WHERE deleted = 0 AND create_time >= DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY)
            GROUP BY DATE(create_time), DATE_FORMAT(create_time, '%Y-%m-%d')
            ORDER BY DATE(create_time)
            """)
    List<DashboardChartItemVO> selectDiagnosisTrend();

    @Select("""
            SELECT DATE_FORMAT(create_time, '%Y-%m-%d') AS label, COUNT(*) AS value
            FROM work_order
            WHERE deleted = 0 AND create_time >= DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY)
            GROUP BY DATE(create_time), DATE_FORMAT(create_time, '%Y-%m-%d')
            ORDER BY DATE(create_time)
            """)
    List<DashboardChartItemVO> selectWorkOrderTrend();

    @Select("""
            SELECT COALESCE(NULLIF(final_disease_name, ''), NULLIF(ai_disease_name, ''), 'Unknown') AS label,
                   COUNT(*) AS value
            FROM diagnosis_record
            WHERE deleted = 0
            GROUP BY COALESCE(NULLIF(final_disease_name, ''), NULLIF(ai_disease_name, ''), 'Unknown')
            ORDER BY value DESC
            LIMIT 8
            """)
    List<DashboardChartItemVO> selectDiseaseDistribution();

    @Select("""
            SELECT COALESCE(NULLIF(final_severity, ''), NULLIF(ai_severity, ''), 'UNKNOWN') AS label,
                   COUNT(*) AS value
            FROM diagnosis_record
            WHERE deleted = 0
            GROUP BY COALESCE(NULLIF(final_severity, ''), NULLIF(ai_severity, ''), 'UNKNOWN')
            ORDER BY value DESC
            """)
    List<DashboardChartItemVO> selectSeverityDistribution();

    @Select("""
            SELECT status AS label, COUNT(*) AS value
            FROM work_order
            WHERE deleted = 0
            GROUP BY status
            ORDER BY value DESC
            """)
    List<DashboardChartItemVO> selectWorkOrderStatusDistribution();

    @Select("""
            SELECT priority AS label, COUNT(*) AS value
            FROM work_order
            WHERE deleted = 0
            GROUP BY priority
            ORDER BY
                CASE priority
                    WHEN 'URGENT' THEN 1
                    WHEN 'HIGH' THEN 2
                    WHEN 'MEDIUM' THEN 3
                    WHEN 'LOW' THEN 4
                    ELSE 5
                END
            """)
    List<DashboardChartItemVO> selectPriorityDistribution();

    @Select("""
            SELECT w.id, w.order_no, w.title, w.priority, w.status, w.work_type,
                   f.farm_name, g.greenhouse_name, p.plot_name,
                   assignee.username AS assigneeName,
                   w.due_time, w.create_time
            FROM work_order w
            INNER JOIN farm_base f ON f.id = w.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = w.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = w.plot_id AND p.deleted = 0
            LEFT JOIN sys_user assignee ON assignee.id = w.assignee_id AND assignee.deleted = 0
            WHERE w.deleted = 0 AND w.status IN ('PENDING', 'PROCESSING')
            ORDER BY
                CASE w.priority
                    WHEN 'URGENT' THEN 1
                    WHEN 'HIGH' THEN 2
                    WHEN 'MEDIUM' THEN 3
                    WHEN 'LOW' THEN 4
                    ELSE 5
                END,
                COALESCE(w.due_time, '2999-12-31 23:59:59') ASC,
                w.create_time DESC
            LIMIT 6
            """)
    List<DashboardTodoWorkOrderVO> selectTodoWorkOrders();
}
