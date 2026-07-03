package com.lxy.agrivision.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.farm.dto.CropBatchPageQuery;
import com.lxy.agrivision.farm.entity.CropBatch;
import com.lxy.agrivision.farm.vo.CropBatchVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CropBatchMapper extends BaseMapper<CropBatch> {

    @Select("""
            <script>
            SELECT b.*, f.farm_name, g.greenhouse_name, p.plot_name
            FROM crop_batch b
            INNER JOIN farm_base f ON f.id = b.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = b.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = b.plot_id AND p.deleted = 0
            WHERE b.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (b.crop_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR b.variety LIKE CONCAT('%', #{query.keyword}, '%')
                     OR b.batch_code LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.farmId != null">AND b.farm_id = #{query.farmId}</if>
            <if test="query.greenhouseId != null">AND b.greenhouse_id = #{query.greenhouseId}</if>
            <if test="query.plotId != null">AND b.plot_id = #{query.plotId}</if>
            <if test="query.growthStage != null and query.growthStage != ''">
                AND b.growth_stage = #{query.growthStage}
            </if>
            <if test="query.status != null and query.status != ''">AND b.status = #{query.status}</if>
            ORDER BY b.id DESC
            </script>
            """)
    Page<CropBatchVO> selectPageVO(Page<CropBatchVO> page, @Param("query") CropBatchPageQuery query);

    @Select("""
            SELECT b.*, f.farm_name, g.greenhouse_name, p.plot_name
            FROM crop_batch b
            INNER JOIN farm_base f ON f.id = b.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = b.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = b.plot_id AND p.deleted = 0
            WHERE b.id = #{id} AND b.deleted = 0
            """)
    CropBatchVO selectVOById(@Param("id") Long id);

    @Select("""
            SELECT b.*, f.farm_name, g.greenhouse_name, p.plot_name
            FROM crop_batch b
            INNER JOIN farm_base f ON f.id = b.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = b.greenhouse_id AND g.deleted = 0
            INNER JOIN farm_plot p ON p.id = b.plot_id AND p.deleted = 0
            WHERE b.plot_id = #{plotId} AND b.deleted = 0
            ORDER BY b.planting_date DESC, b.id DESC
            """)
    List<CropBatchVO> selectByPlotId(@Param("plotId") Long plotId);
}
