package com.lxy.agrivision.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lxy.agrivision.auth.service.AuthSessionService;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.system.dto.PermissionCreateRequest;
import com.lxy.agrivision.system.dto.PermissionUpdateRequest;
import com.lxy.agrivision.system.entity.SysPermission;
import com.lxy.agrivision.system.mapper.SysPermissionMapper;
import com.lxy.agrivision.system.mapper.SysRolePermissionMapper;
import com.lxy.agrivision.system.mapper.SysUserRoleMapper;
import com.lxy.agrivision.system.service.SysPermissionService;
import com.lxy.agrivision.system.vo.PermissionTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SysPermissionServiceImpl implements SysPermissionService {

    private final SysPermissionMapper permissionMapper;
    private final SysRolePermissionMapper rolePermissionMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final AuthSessionService authSessionService;

    @Override
    public List<PermissionTreeVO> tree() {
        List<SysPermission> permissions = permissionMapper.selectList(
                new LambdaQueryWrapper<SysPermission>()
                        .orderByAsc(SysPermission::getSort)
                        .orderByAsc(SysPermission::getId));

        Map<Long, PermissionTreeVO> nodes = new LinkedHashMap<>();
        permissions.forEach(permission -> nodes.put(permission.getId(), toVO(permission)));

        List<PermissionTreeVO> roots = new ArrayList<>();
        nodes.values().forEach(node -> {
            PermissionTreeVO parent = nodes.get(node.getParentId());
            if (node.getParentId() == 0 || parent == null) {
                roots.add(node);
            } else {
                parent.getChildren().add(node);
            }
        });
        return roots;
    }

    @Override
    public PermissionTreeVO getDetail(Long id) {
        return toVO(getRequired(id));
    }

    @Override
    public Long create(PermissionCreateRequest request) {
        validateStatus(request.getStatus());
        validateParent(request.getParentId(), null);
        ensureCodeUnique(request.getPermissionCode(), null);

        SysPermission permission = new SysPermission();
        copyCreateRequest(request, permission);
        permissionMapper.insert(permission);
        return permission.getId();
    }

    @Override
    @Transactional
    public void update(Long id, PermissionUpdateRequest request) {
        SysPermission permission = getRequired(id);
        validateStatus(request.getStatus());
        validateParent(request.getParentId(), id);
        ensureCodeUnique(request.getPermissionCode(), id);

        permission.setParentId(request.getParentId());
        permission.setPermissionName(request.getPermissionName().trim());
        permission.setPermissionCode(request.getPermissionCode().trim());
        permission.setPermissionType(request.getPermissionType().trim());
        permission.setPath(trimToNull(request.getPath()));
        permission.setHttpMethod(upperToNull(request.getHttpMethod()));
        permission.setIcon(trimToNull(request.getIcon()));
        permission.setSort(request.getSort() == null ? 0 : request.getSort());
        permission.setStatus(request.getStatus());
        permissionMapper.updateById(permission);
        invalidatePermissionUsers(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        long childCount = permissionMapper.selectCount(
                new LambdaQueryWrapper<SysPermission>().eq(SysPermission::getParentId, id));
        if (childCount > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "请先删除当前权限的子节点");
        }
        if (rolePermissionMapper.countByPermissionId(id) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "权限已分配给角色，不能删除");
        }
        permissionMapper.deleteById(id);
    }

    private void copyCreateRequest(PermissionCreateRequest request, SysPermission permission) {
        permission.setParentId(request.getParentId());
        permission.setPermissionName(request.getPermissionName().trim());
        permission.setPermissionCode(request.getPermissionCode().trim());
        permission.setPermissionType(request.getPermissionType().trim());
        permission.setPath(trimToNull(request.getPath()));
        permission.setHttpMethod(upperToNull(request.getHttpMethod()));
        permission.setIcon(trimToNull(request.getIcon()));
        permission.setSort(request.getSort() == null ? 0 : request.getSort());
        permission.setStatus(request.getStatus());
    }

    private void validateParent(Long parentId, Long currentId) {
        if (parentId == null || parentId < 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "父权限ID不正确");
        }
        if (parentId == 0) {
            return;
        }
        if (parentId.equals(currentId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "权限不能将自己设为父节点");
        }
        SysPermission parent = getRequired(parentId);
        while (currentId != null && parent.getParentId() != null && parent.getParentId() != 0) {
            if (currentId.equals(parent.getParentId())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "权限父子关系不能形成循环");
            }
            parent = getRequired(parent.getParentId());
        }
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<SysPermission>()
                .eq(SysPermission::getPermissionCode, code.trim())
                .ne(excludeId != null, SysPermission::getId, excludeId);
        if (permissionMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "权限标识已存在");
        }
    }

    private void invalidatePermissionUsers(Long permissionId) {
        rolePermissionMapper.selectRoleIdsByPermissionId(permissionId).stream()
                .flatMap(roleId -> userRoleMapper.selectUserIdsByRoleId(roleId).stream())
                .distinct()
                .forEach(authSessionService::removeUserSessions);
    }

    private SysPermission getRequired(Long id) {
        SysPermission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "权限不存在");
        }
        return permission;
    }

    private PermissionTreeVO toVO(SysPermission permission) {
        return PermissionTreeVO.builder()
                .id(permission.getId())
                .parentId(permission.getParentId())
                .permissionName(permission.getPermissionName())
                .permissionCode(permission.getPermissionCode())
                .permissionType(permission.getPermissionType())
                .path(permission.getPath())
                .httpMethod(permission.getHttpMethod())
                .icon(permission.getIcon())
                .sort(permission.getSort())
                .status(permission.getStatus())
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

    private String upperToNull(String value) {
        return StringUtils.hasText(value) ? value.trim().toUpperCase() : null;
    }
}
