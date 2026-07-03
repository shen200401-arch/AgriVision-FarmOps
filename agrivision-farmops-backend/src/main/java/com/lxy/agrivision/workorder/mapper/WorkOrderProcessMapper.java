package com.lxy.agrivision.workorder.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxy.agrivision.workorder.entity.WorkOrderProcess;
import com.lxy.agrivision.workorder.vo.WorkOrderProcessVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface WorkOrderProcessMapper extends BaseMapper<WorkOrderProcess> {

    @Select("""
            SELECT p.*, u.username AS operator_name
            FROM work_order_process p
            INNER JOIN sys_user u ON u.id = p.operator_id AND u.deleted = 0
            WHERE p.work_order_id = #{workOrderId} AND p.deleted = 0
            ORDER BY p.id ASC
            """)
    List<WorkOrderProcessVO> selectByWorkOrderId(@Param("workOrderId") Long workOrderId);
}
