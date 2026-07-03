package com.lxy.agrivision.auth.service;

import com.lxy.agrivision.auth.security.LoginUser;
import com.lxy.agrivision.system.entity.SysPermission;
import com.lxy.agrivision.system.entity.SysRole;
import com.lxy.agrivision.system.entity.SysUser;
import com.lxy.agrivision.system.mapper.SysPermissionMapper;
import com.lxy.agrivision.system.mapper.SysRoleMapper;
import com.lxy.agrivision.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }

        LinkedHashSet<String> roles = roleMapper.selectEnabledByUserId(user.getId()).stream()
                .map(SysRole::getRoleCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        LinkedHashSet<String> permissions = permissionMapper.selectEnabledByUserId(user.getId()).stream()
                .map(SysPermission::getPermissionCode)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        return LoginUser.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .password(user.getPassword())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .enabled(Integer.valueOf(1).equals(user.getStatus()))
                .roles(roles)
                .permissions(permissions)
                .build();
    }
}
