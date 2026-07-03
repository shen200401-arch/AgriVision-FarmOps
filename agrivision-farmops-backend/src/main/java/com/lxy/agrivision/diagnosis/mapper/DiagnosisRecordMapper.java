package com.lxy.agrivision.diagnosis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.diagnosis.dto.DiagnosisRecordPageQuery;
import com.lxy.agrivision.diagnosis.entity.DiagnosisRecord;
import com.lxy.agrivision.diagnosis.vo.DiagnosisDetailVO;
import com.lxy.agrivision.diagnosis.vo.DiagnosisRecordVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface DiagnosisRecordMapper extends BaseMapper<DiagnosisRecord> {

    @Select("""
            <script>
            SELECT r.*, f.farm_name, g.greenhouse_name, p.plot_name, b.batch_code,
                   u.username AS uploader_name
            FROM diagnosis_record r
            INNER JOIN farm_base f ON f.id = r.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = r.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = r.plot_id AND p.deleted = 0
            LEFT JOIN crop_batch b ON b.id = r.crop_batch_id AND b.deleted = 0
            INNER JOIN sys_user u ON u.id = r.uploader_id AND u.deleted = 0
            WHERE r.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (r.record_no LIKE CONCAT('%', #{query.keyword}, '%')
                     OR r.ai_disease_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR r.final_disease_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR f.farm_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR g.greenhouse_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR p.plot_name LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.farmId != null">AND r.farm_id = #{query.farmId}</if>
            <if test="query.greenhouseId != null">AND r.greenhouse_id = #{query.greenhouseId}</if>
            <if test="query.plotId != null">AND r.plot_id = #{query.plotId}</if>
            <if test="query.diseaseId != null">
                AND COALESCE(r.final_disease_id, r.ai_disease_id) = #{query.diseaseId}
            </if>
            <if test="query.severity != null and query.severity != ''">
                AND COALESCE(r.final_severity, r.ai_severity) = #{query.severity}
            </if>
            <if test="query.status != null and query.status != ''">AND r.status = #{query.status}</if>
            <if test="query.startTime != null">AND r.create_time &gt;= #{query.startTime}</if>
            <if test="query.endTime != null">AND r.create_time &lt;= #{query.endTime}</if>
            ORDER BY r.id DESC
            </script>
            """)
    Page<DiagnosisRecordVO> selectPageVO(Page<DiagnosisRecordVO> page,
                                         @Param("query") DiagnosisRecordPageQuery query);

    @Select("""
            SELECT r.*, f.farm_name, g.greenhouse_name, p.plot_name, b.batch_code,
                   u.username AS uploader_name
            FROM diagnosis_record r
            INNER JOIN farm_base f ON f.id = r.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = r.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = r.plot_id AND p.deleted = 0
            LEFT JOIN crop_batch b ON b.id = r.crop_batch_id AND b.deleted = 0
            INNER JOIN sys_user u ON u.id = r.uploader_id AND u.deleted = 0
            WHERE r.id = #{id} AND r.deleted = 0
            """)
    DiagnosisDetailVO selectDetailById(@Param("id") Long id);
}
