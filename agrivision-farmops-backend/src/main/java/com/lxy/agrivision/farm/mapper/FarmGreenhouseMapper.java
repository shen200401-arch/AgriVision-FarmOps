package com.lxy.agrivision.farm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.farm.dto.GreenhousePageQuery;
import com.lxy.agrivision.farm.entity.FarmGreenhouse;
import com.lxy.agrivision.farm.vo.GreenhouseVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FarmGreenhouseMapper extends BaseMapper<FarmGreenhouse> {

    @Select("""
            <script>
            SELECT g.*, f.farm_name
            FROM farm_greenhouse g
            INNER JOIN farm_base f ON f.id = g.farm_id AND f.deleted = 0
            WHERE g.deleted = 0
            <if test="query.keyword != null and query.keyword != ''">
                AND (g.greenhouse_name LIKE CONCAT('%', #{query.keyword}, '%')
                     OR g.greenhouse_code LIKE CONCAT('%', #{query.keyword}, '%')
                     OR g.manager_name LIKE CONCAT('%', #{query.keyword}, '%'))
            </if>
            <if test="query.farmId != null">AND g.farm_id = #{query.farmId}</if>
            <if test="query.status != null">AND g.status = #{query.status}</if>
            <if test="query.greenhouseType != null and query.greenhouseType != ''">
                AND g.greenhouse_type = #{query.greenhouseType}
            </if>
            ORDER BY g.id DESC
            </script>
            """)
    Page<GreenhouseVO> selectPageVO(Page<GreenhouseVO> page, @Param("query") GreenhousePageQuery query);

    @Select("""
            SELECT g.*, f.farm_name
            FROM farm_greenhouse g
            INNER JOIN farm_base f ON f.id = g.farm_id AND f.deleted = 0
            WHERE g.id = #{id} AND g.deleted = 0
            """)
    GreenhouseVO selectVOById(@Param("id") Long id);

    @Select("""
            SELECT g.*, f.farm_name
            FROM farm_greenhouse g
            INNER JOIN farm_base f ON f.id = g.farm_id AND f.deleted = 0
            WHERE g.farm_id = #{farmId} AND g.status = 1 AND g.deleted = 0
            ORDER BY g.greenhouse_name, g.id
            """)
    List<GreenhouseVO> selectEnabledByFarmId(@Param("farmId") Long farmId);
}
