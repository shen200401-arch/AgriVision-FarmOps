package com.lxy.agrivision.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxy.agrivision.system.entity.SysPermission;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    @Select("""
            SELECT DISTINCT p.* FROM sys_permission p
            INNER JOIN sys_role_permission rp ON rp.permission_id = p.id
            INNER JOIN sys_role r ON r.id = rp.role_id AND r.deleted = 0 AND r.status = 1
            INNER JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND p.deleted = 0 AND p.status = 1
            ORDER BY p.sort, p.id
            """)
    List<SysPermission> selectEnabledByUserId(@Param("userId") Long userId);
}
