package com.lxy.agrivision.system.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.system.dto.RoleCreateRequest;
import com.lxy.agrivision.system.dto.RolePageQuery;
import com.lxy.agrivision.system.dto.RolePermissionAssignRequest;
import com.lxy.agrivision.system.dto.RoleUpdateRequest;
import com.lxy.agrivision.system.vo.RoleVO;

public interface SysRoleService {

    PageResult<RoleVO> page(RolePageQuery query);

    RoleVO getDetail(Long id);

    Long create(RoleCreateRequest request);

    void update(Long id, RoleUpdateRequest request);

    void delete(Long id);

    void assignPermissions(Long id, RolePermissionAssignRequest request);
}
