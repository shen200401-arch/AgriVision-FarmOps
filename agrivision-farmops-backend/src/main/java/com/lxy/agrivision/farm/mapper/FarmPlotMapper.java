package com.lxy.agrivision.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.farm.dto.PlotPageQuery;
import com.lxy.agrivision.farm.entity.FarmPlot;
import com.lxy.agrivision.farm.vo.PlotVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FarmPlotMapper extends BaseMapper<FarmPlot> {

    @Select("""
            <script>
            SELECT p.*, f.farm_name, g.greenhouse_name
            FROM farm_plot p
            INNER JOIN farm_base f ON f.id = p.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = p.greenhouse_id AND g.deleted = 0
            WHERE p.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (p.plot_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR p.plot_code LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.farmId != null">AND p.farm_id = #{query.farmId}</if>
            <if test="query.greenhouseId != null">AND p.greenhouse_id = #{query.greenhouseId}</if>
            <if test="query.status != null">AND p.status = #{query.status}</if>
            <if test="query.soilType != null and query.soilType != ''">AND p.soil_type = #{query.soilType}</if>
            <if test="query.irrigationType != null and query.irrigationType != ''">
                AND p.irrigation_type = #{query.irrigationType}
            </if>
            ORDER BY p.id DESC
            </script>
            """)
    Page<PlotVO> selectPageVO(Page<PlotVO> page, @Param("query") PlotPageQuery query);

    @Select("""
            SELECT p.*, f.farm_name, g.greenhouse_name
            FROM farm_plot p
            INNER JOIN farm_base f ON f.id = p.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = p.greenhouse_id AND g.deleted = 0
            WHERE p.id = #{id} AND p.deleted = 0
            """)
    PlotVO selectVOById(@Param("id") Long id);

    @Select("""
            SELECT p.*, f.farm_name, g.greenhouse_name
            FROM farm_plot p
            INNER JOIN farm_base f ON f.id = p.farm_id AND f.deleted = 0
            INNER JOIN farm_greenhouse g ON g.id = p.greenhouse_id AND g.deleted = 0
            WHERE p.greenhouse_id = #{greenhouseId} AND p.status = 1 AND p.deleted = 0
            ORDER BY p.plot_name, p.id
            """)
    List<PlotVO> selectEnabledByGreenhouseId(@Param("greenhouseId") Long greenhouseId);
}
