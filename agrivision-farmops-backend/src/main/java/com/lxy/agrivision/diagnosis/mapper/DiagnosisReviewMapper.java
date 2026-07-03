package com.lxy.agrivision.diagnosis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxy.agrivision.diagnosis.entity.DiagnosisReview;
import com.lxy.agrivision.diagnosis.vo.DiagnosisReviewVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface DiagnosisReviewMapper extends BaseMapper<DiagnosisReview> {

    @Select("""
            SELECT r.*, u.username AS reviewer_name
            FROM diagnosis_review r
            INNER JOIN sys_user u ON u.id = r.reviewer_id AND u.deleted = 0
            WHERE r.record_id = #{recordId} AND r.deleted = 0
            ORDER BY r.review_time DESC, r.id DESC
            """)
    List<DiagnosisReviewVO> selectByRecordId(@Param("recordId") Long recordId);
}
