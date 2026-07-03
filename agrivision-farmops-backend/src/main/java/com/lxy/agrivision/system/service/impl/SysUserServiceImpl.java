package com.lxy.agrivision.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.auth.service.AuthSessionService;
import com.lxy.agrivision.auth.utils.SecurityUtils;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.system.dto.UserCreateRequest;
import com.lxy.agrivision.system.dto.UserPageQuery;
import com.lxy.agrivision.system.dto.UserStatusRequest;
import com.lxy.agrivision.system.dto.UserUpdateRequest;
import com.lxy.agrivision.system.entity.SysRole;
import com.lxy.agrivision.system.entity.SysUser;
import com.lxy.agrivision.system.entity.SysUserRole;
import com.lxy.agrivision.system.mapper.SysRoleMapper;
import com.lxy.agrivision.system.mapper.SysUserMapper;
import com.lxy.agrivision.system.mapper.SysUserRoleMapper;
import com.lxy.agrivision.system.service.SysUserService;
import com.lxy.agrivision.system.vo.RoleSimpleVO;
import com.lxy.agrivision.system.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private static final long ADMIN_USER_ID = 1L;
    private static final long ADMIN_ROLE_ID = 1L;

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthSessionService authSessionService;

    @Override
    public PageResult<UserVO> page(UserPageQuery query) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .like(StringUtils.hasText(query.getUsername()), SysUser::getUsername, query.getUsername())
                .like(StringUtils.hasText(query.getNickname()), SysUser::getNickname, query.getNickname())
                .eq(query.getStatus() != null, SysUser::getStatus, query.getStatus())
                .orderByDesc(SysUser::getId);
        Page<SysUser> page = userMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<UserVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public UserVO getDetail(Long id) {
        return toVO(getRequired(id));
    }

    @Override
    @Transactional
    public Long create(UserCreateRequest request) {
        validateStatus(request.getStatus());
        String username = request.getUsername().trim();
        ensureUsernameUnique(username, null);
        validateRoleIds(request.getRoleIds());

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname().trim());
        user.setEmail(trimToNull(request.getEmail()));
        user.setPhone(trimToNull(request.getPhone()));
        user.setAvatar(trimToNull(request.getAvatar()));
        user.setStatus(request.getStatus());
        userMapper.insert(user);
        saveUserRoles(user.getId(), request.getRoleIds());
        return user.getId();
    }

    @Override
    @Transactional
    public void update(Long id, UserUpdateRequest request) {
        SysUser existing = getRequired(id);
        validateStatus(request.getStatus());
        String username = request.getUsername().trim();
        ensureUsernameUnique(username, id);
        validateRoleIds(request.getRoleIds());

        if (ADMIN_USER_ID == id.longValue()) {
            if (!"admin".equals(username)
                    || !Integer.valueOf(1).equals(request.getStatus())
                    || !request.getRoleIds().contains(ADMIN_ROLE_ID)) {
                throw new BusinessException(ResultCode.CONFLICT, "内置管理员账号、状态和 ADMIN 角色不能修改");
            }
        }

        existing.setUsername(username);
        if (StringUtils.hasText(request.getPassword())) {
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        existing.setNickname(request.getNickname().trim());
        existing.setEmail(trimToNull(request.getEmail()));
        existing.setPhone(trimToNull(request.getPhone()));
        existing.setAvatar(trimToNull(request.getAvatar()));
        existing.setStatus(request.getStatus());
        userMapper.updateById(existing);

        userRoleMapper.deleteByUserId(id);
        saveUserRoles(id, request.getRoleIds());
        authSessionService.removeUserSessions(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (ADMIN_USER_ID == id.longValue()) {
            throw new BusinessException(ResultCode.CONFLICT, "内置管理员不能删除");
        }
        if (id.equals(SecurityUtils.getCurrentUserId())) {
            throw new BusinessException(ResultCode.CONFLICT, "不能删除当前登录账号");
        }
        getRequired(id);
        userRoleMapper.deleteByUserId(id);
        userMapper.deleteById(id);
        authSessionService.removeUserSessions(id);
    }

    @Override
    public void updateStatus(Long id, UserStatusRequest request) {
        validateStatus(request.getStatus());
        if (ADMIN_USER_ID == id.longValue()) {
            throw new BusinessException(ResultCode.CONFLICT, "内置管理员不能禁用");
        }
        if (id.equals(SecurityUtils.getCurrentUserId()) && Integer.valueOf(0).equals(request.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "不能禁用当前登录账号");
        }
        SysUser user = getRequired(id);
        user.setStatus(request.getStatus());
        userMapper.updateById(user);
        authSessionService.removeUserSessions(id);
    }

    private SysUser getRequired(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private void ensureUsernameUnique(String username, Long excludeId) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .ne(excludeId != null, SysUser::getId, excludeId);
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已存在");
        }
    }

    private void validateRoleIds(Set<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        List<SysRole> roles = roleMapper.selectBatchIds(roleIds);
        boolean valid = roles.size() == roleIds.size()
                && roles.stream().allMatch(role -> Integer.valueOf(1).equals(role.getStatus()));
        if (!valid) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "包含不存在或已禁用的角色");
        }
    }

    private void saveUserRoles(Long userId, Set<Long> roleIds) {
        if (roleIds == null) {
            return;
        }
        roleIds.forEach(roleId -> {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            userRoleMapper.insert(userRole);
        });
    }

    private UserVO toVO(SysUser user) {
        List<RoleSimpleVO> roles = roleMapper.selectByUserId(user.getId()).stream()
                .map(role -> RoleSimpleVO.builder()
                        .id(role.getId())
                        .roleName(role.getRoleName())
                        .roleCode(role.getRoleCode())
                        .build())
                .toList();
        return UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .status(user.getStatus())
                .lastLoginTime(user.getLastLoginTime())
                .lastLoginIp(user.getLastLoginIp())
                .roles(roles == null ? Collections.emptyList() : roles)
                .createTime(user.getCreateTime())
                .updateTime(user.getUpdateTime())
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
