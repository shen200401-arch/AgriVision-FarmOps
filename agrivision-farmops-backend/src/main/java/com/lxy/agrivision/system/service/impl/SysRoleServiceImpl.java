package com.lxy.agrivision.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.auth.service.AuthSessionService;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.system.dto.RoleCreateRequest;
import com.lxy.agrivision.system.dto.RolePageQuery;
import com.lxy.agrivision.system.dto.RolePermissionAssignRequest;
import com.lxy.agrivision.system.dto.RoleUpdateRequest;
import com.lxy.agrivision.system.entity.SysPermission;
import com.lxy.agrivision.system.entity.SysRole;
import com.lxy.agrivision.system.entity.SysRolePermission;
import com.lxy.agrivision.system.mapper.SysPermissionMapper;
import com.lxy.agrivision.system.mapper.SysRoleMapper;
import com.lxy.agrivision.system.mapper.SysRolePermissionMapper;
import com.lxy.agrivision.system.mapper.SysUserRoleMapper;
import com.lxy.agrivision.system.service.SysRoleService;
import com.lxy.agrivision.system.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl implements SysRoleService {

    private static final long ADMIN_ROLE_ID = 1L;

    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final AuthSessionService authSessionService;

    @Override
    public PageResult<RoleVO> page(RolePageQuery query) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .like(StringUtils.hasText(query.getRoleName()), SysRole::getRoleName, query.getRoleName())
                .like(StringUtils.hasText(query.getRoleCode()), SysRole::getRoleCode, query.getRoleCode())
                .eq(query.getStatus() != null, SysRole::getStatus, query.getStatus())
                .orderByAsc(SysRole::getSort)
                .orderByDesc(SysRole::getId);
        Page<SysRole> page = roleMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<RoleVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public RoleVO getDetail(Long id) {
        return toVO(getRequired(id));
    }

    @Override
    public Long create(RoleCreateRequest request) {
        validateStatus(request.getStatus());
        ensureCodeUnique(request.getRoleCode(), null);
        SysRole role = new SysRole();
        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim());
        role.setDescription(trimToNull(request.getDescription()));
        role.setStatus(request.getStatus());
        role.setSort(request.getSort() == null ? 0 : request.getSort());
        roleMapper.insert(role);
        return role.getId();
    }

    @Override
    @Transactional
    public void update(Long id, RoleUpdateRequest request) {
        SysRole role = getRequired(id);
        validateStatus(request.getStatus());
        ensureCodeUnique(request.getRoleCode(), id);
        if (ADMIN_ROLE_ID == id.longValue()
                && (!"ADMIN".equals(request.getRoleCode()) || !Integer.valueOf(1).equals(request.getStatus()))) {
            throw new BusinessException(ResultCode.CONFLICT, "内置 ADMIN 角色标识和状态不能修改");
        }

        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim());
        role.setDescription(trimToNull(request.getDescription()));
        role.setStatus(request.getStatus());
        role.setSort(request.getSort() == null ? 0 : request.getSort());
        roleMapper.updateById(role);
        invalidateRoleUsers(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (ADMIN_ROLE_ID == id.longValue()) {
            throw new BusinessException(ResultCode.CONFLICT, "内置 ADMIN 角色不能删除");
        }
        getRequired(id);
        if (userRoleMapper.countByRoleId(id) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "角色仍被用户使用，不能删除");
        }
        rolePermissionMapper.deleteByRoleId(id);
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assignPermissions(Long id, RolePermissionAssignRequest request) {
        getRequired(id);
        Set<Long> permissionIds = request.getPermissionIds();
        if (permissionIds != null && !permissionIds.isEmpty()) {
            List<SysPermission> permissions = permissionMapper.selectBatchIds(permissionIds);
            if (permissions.size() != permissionIds.size()) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "包含不存在的权限");
            }
        }

        rolePermissionMapper.deleteByRoleId(id);
        if (permissionIds != null) {
            permissionIds.forEach(permissionId -> {
                SysRolePermission rolePermission = new SysRolePermission();
                rolePermission.setRoleId(id);
                rolePermission.setPermissionId(permissionId);
                rolePermissionMapper.insert(rolePermission);
            });
        }
        invalidateRoleUsers(id);
    }

    private SysRole getRequired(Long id) {
        SysRole role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }
        return role;
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, code.trim())
                .ne(excludeId != null, SysRole::getId, excludeId);
        if (roleMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "角色标识已存在");
        }
    }

    private void invalidateRoleUsers(Long roleId) {
        userRoleMapper.selectUserIdsByRoleId(roleId).forEach(authSessionService::removeUserSessions);
    }

    private RoleVO toVO(SysRole role) {
        return RoleVO.builder()
                .id(role.getId())
                .roleName(role.getRoleName())
                .roleCode(role.getRoleCode())
                .description(role.getDescription())
                .status(role.getStatus())
                .sort(role.getSort())
                .permissionIds(rolePermissionMapper.selectPermissionIdsByRoleId(role.getId()))
                .createTime(role.getCreateTime())
                .updateTime(role.getUpdateTime())
                .build();
    }

    private void validateStatus(Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态只能为 0 或 1");
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
