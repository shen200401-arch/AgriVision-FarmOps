package com.lxy.agrivision.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lxy.agrivision.system.entity.SysRole;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface SysRoleMapper extends BaseMapper<SysRole> {

    @Select("""
            SELECT r.* FROM sys_role r
            INNER JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.deleted = 0
            ORDER BY r.sort, r.id
            """)
    List<SysRole> selectByUserId(@Param("userId") Long userId);

    @Select("""
            SELECT r.* FROM sys_role r
            INNER JOIN sys_user_role ur ON ur.role_id = r.id
            WHERE ur.user_id = #{userId} AND r.deleted = 0 AND r.status = 1
            ORDER BY r.sort, r.id
            """)
    List<SysRole> selectEnabledByUserId(@Param("userId") Long userId);
}
