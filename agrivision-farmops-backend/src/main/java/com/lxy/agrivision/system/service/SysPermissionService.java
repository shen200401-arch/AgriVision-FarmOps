package com.lxy.agrivision.system.service;

import com.lxy.agrivision.system.dto.PermissionCreateRequest;
import com.lxy.agrivision.system.dto.PermissionUpdateRequest;
import com.lxy.agrivision.system.vo.PermissionTreeVO;

import java.util.List;

public interface SysPermissionService {

    List<PermissionTreeVO> tree();

    PermissionTreeVO getDetail(Long id);

    Long create(PermissionCreateRequest request);

    void update(Long id, PermissionUpdateRequest request);

    void delete(Long id);
}
