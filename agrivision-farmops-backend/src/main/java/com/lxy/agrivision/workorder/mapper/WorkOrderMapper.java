package com.lxy.agrivision.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.workorder.dto.WorkOrderPageQuery;
import com.lxy.agrivision.workorder.entity.WorkOrder;
import com.lxy.agrivision.workorder.vo.WorkOrderDetailVO;
import com.lxy.agrivision.workorder.vo.WorkOrderVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface WorkOrderMapper extends BaseMapper<WorkOrder> {

    @Select("""
            <script>
            SELECT w.*, f.farm_name, g.greenhouse_name, p.plot_name, b.batch_code,
                   d.record_no AS diagnosis_record_no,
                   creator.username AS creator_name,
                   assignee.username AS assignee_name
            FROM work_order w
            INNER JOIN farm_base f ON f.id = w.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = w.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = w.plot_id AND p.deleted = 0
            LEFT JOIN crop_batch b ON b.id = w.crop_batch_id AND b.deleted = 0
            LEFT JOIN diagnosis_record d ON d.id = w.diagnosis_record_id AND d.deleted = 0
            INNER JOIN sys_user creator ON creator.id = w.creator_id AND creator.deleted = 0
            LEFT JOIN sys_user assignee ON assignee.id = w.assignee_id AND assignee.deleted = 0
            WHERE w.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (w.order_no LIKE CONCAT('%', #{query.keyword}, '%')
                     OR w.title LIKE CONCAT('%', #{query.keyword}, '%')
                     OR w.description LIKE CONCAT('%', #{query.keyword}, '%')
                     OR w.result LIKE CONCAT('%', #{query.keyword}, '%')
                     OR f.farm_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR g.greenhouse_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR p.plot_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR d.record_no LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.farmId != null">AND w.farm_id = #{query.farmId}</if>
            <if test="query.greenhouseId != null">AND w.greenhouse_id = #{query.greenhouseId}</if>
            <if test="query.plotId != null">AND w.plot_id = #{query.plotId}</if>
            <if test="query.cropBatchId != null">AND w.crop_batch_id = #{query.cropBatchId}</if>
            <if test="query.diagnosisRecordId != null">AND w.diagnosis_record_id = #{query.diagnosisRecordId}</if>
            <if test="query.creatorId != null">AND w.creator_id = #{query.creatorId}</if>
            <if test="query.assigneeId != null">AND w.assignee_id = #{query.assigneeId}</if>
            <if test="query.sourceType != null and query.sourceType != ''">AND w.source_type = #{query.sourceType}</if>
            <if test="query.workType != null and query.workType != ''">AND w.work_type = #{query.workType}</if>
            <if test="query.priority != null and query.priority != ''">AND w.priority = #{query.priority}</if>
            <if test="query.status != null and query.status != ''">AND w.status = #{query.status}</if>
            <if test="query.startTime != null">AND w.create_time &gt;= #{query.startTime}</if>
            <if test="query.endTime != null">AND w.create_time &lt;= #{query.endTime}</if>
            ORDER BY w.id DESC
            </script>
            """)
    Page<WorkOrderVO> selectPageVO(Page<WorkOrderVO> page, @Param("query") WorkOrderPageQuery query);

    @Select("""
            SELECT w.*, f.farm_name, g.greenhouse_name, p.plot_name, b.batch_code,
                   d.record_no AS diagnosis_record_no,
                   creator.username AS creator_name,
                   assignee.username AS assignee_name
            FROM work_order w
            INNER JOIN farm_base f ON f.id = w.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = w.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = w.plot_id AND p.deleted = 0
            LEFT JOIN crop_batch b ON b.id = w.crop_batch_id AND b.deleted = 0
            LEFT JOIN diagnosis_record d ON d.id = w.diagnosis_record_id AND d.deleted = 0
            INNER JOIN sys_user creator ON creator.id = w.creator_id AND creator.deleted = 0
            LEFT JOIN sys_user assignee ON assignee.id = w.assignee_id AND assignee.deleted = 0
            WHERE w.id = #{id} AND w.deleted = 0
            """)
    WorkOrderDetailVO selectDetailById(@Param("id") Long id);
}
