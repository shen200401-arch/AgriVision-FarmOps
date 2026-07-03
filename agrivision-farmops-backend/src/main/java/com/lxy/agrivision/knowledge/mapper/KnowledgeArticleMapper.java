package com.lxy.agrivision.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePageQuery;
import com.lxy.agrivision.knowledge.entity.KnowledgeArticle;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface KnowledgeArticleMapper extends BaseMapper<KnowledgeArticle> {

    @Select("""
            <script>
            SELECT a.*, d.disease_name, d.disease_code, d.disease_type
            FROM knowledge_article a
            INNER JOIN disease_category d ON d.id = a.disease_id AND d.deleted = 0
            WHERE a.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (a.article_code LIKE CONCAT('%', #{query.keyword}, '%')
                     OR a.title LIKE CONCAT('%', #{query.keyword}, '%')
                     OR a.summary LIKE CONCAT('%', #{query.keyword}, '%')
                     OR a.symptom_keywords LIKE CONCAT('%', #{query.keyword}, '%')
                     OR d.disease_name LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.diseaseId != null">AND a.disease_id = #{query.diseaseId}</if>
            <if test="query.cropName != null and query.cropName != ''">AND a.crop_name = #{query.cropName}</if>
            <if test="query.applicableStage != null and query.applicableStage != ''">AND a.applicable_stage = #{query.applicableStage}</if>
            <if test="query.severityLevel != null and query.severityLevel != ''">AND a.severity_level = #{query.severityLevel}</if>
            <if test="query.sourceType != null and query.sourceType != ''">AND a.source_type = #{query.sourceType}</if>
            <if test="query.publishStatus != null and query.publishStatus != ''">AND a.publish_status = #{query.publishStatus}</if>
            ORDER BY a.sort_order ASC, a.id DESC
            </script>
            """)
    Page<KnowledgeArticleVO> selectPageVO(Page<KnowledgeArticleVO> page,
                                          @Param("query") KnowledgeArticlePageQuery query);

    @Select("""
            SELECT a.*, d.disease_name, d.disease_code, d.disease_type
            FROM knowledge_article a
            INNER JOIN disease_category d ON d.id = a.disease_id AND d.deleted = 0
            WHERE a.id = #{id} AND a.deleted = 0
            """)
    KnowledgeArticleVO selectDetailById(@Param("id") Long id);

    @Update("""
            UPDATE knowledge_article
            SET view_count = COALESCE(view_count, 0) + 1
            WHERE id = #{id} AND deleted = 0
            """)
    int increaseViewCount(@Param("id") Long id);
}
