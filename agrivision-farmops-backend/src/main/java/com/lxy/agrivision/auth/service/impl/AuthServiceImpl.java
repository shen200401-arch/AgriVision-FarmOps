package com.lxy.agrivision.auth.service.impl;

import com.lxy.agrivision.auth.dto.LoginRequest;
import com.lxy.agrivision.auth.security.LoginSession;
import com.lxy.agrivision.auth.security.LoginUser;
import com.lxy.agrivision.auth.service.AuthService;
import com.lxy.agrivision.auth.service.AuthSessionService;
import com.lxy.agrivision.auth.utils.JwtUtils;
import com.lxy.agrivision.auth.utils.SecurityUtils;
import com.lxy.agrivision.auth.vo.CurrentUserVO;
import com.lxy.agrivision.auth.vo.LoginResultVO;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.common.utils.RequestUtils;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.system.entity.SysLoginLog;
import com.lxy.agrivision.system.entity.SysUser;
import com.lxy.agrivision.system.mapper.SysLoginLogMapper;
import com.lxy.agrivision.system.mapper.SysUserMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final AuthSessionService authSessionService;
    private final SysUserMapper userMapper;
    private final SysLoginLogMapper loginLogMapper;

    @Override
    public LoginResultVO login(LoginRequest request, HttpServletRequest httpServletRequest) {
        String username = request.getUsername().trim();
        String clientIp = RequestUtils.getClientIp(httpServletRequest);
        String userAgent = httpServletRequest.getHeader("User-Agent");

        try {
            Authentication authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(username, request.getPassword()));
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            JwtUtils.GeneratedToken generatedToken = jwtUtils.generateToken(loginUser);

            LoginSession session = LoginSession.builder()
                    .tokenId(generatedToken.tokenId())
                    .userId(loginUser.getUserId())
                    .username(loginUser.getUsername())
                    .nickname(loginUser.getNickname())
                    .avatar(loginUser.getAvatar())
                    .roles(new LinkedHashSet<>(loginUser.getRoles()))
                    .permissions(new LinkedHashSet<>(loginUser.getPermissions()))
                    .expiresAt(generatedToken.expiresAt())
                    .build();
            authSessionService.save(session, Duration.ofSeconds(generatedToken.expiresIn()));

            SysUser updateUser = new SysUser();
            updateUser.setId(loginUser.getUserId());
            updateUser.setLastLoginTime(LocalDateTime.now());
            updateUser.setLastLoginIp(clientIp);
            userMapper.updateById(updateUser);
            saveLoginLog(username, clientIp, userAgent, 1, "登录成功");

            return LoginResultVO.builder()
                    .token(generatedToken.token())
                    .tokenType("Bearer")
                    .expiresIn(generatedToken.expiresIn())
                    .user(toCurrentUser(loginUser))
                    .build();
        } catch (AuthenticationException exception) {
            String message = exception instanceof DisabledException ? "账号已被禁用" : "用户名或密码错误";
            saveLoginLog(username, clientIp, userAgent, 0, message);
            throw new BusinessException(ResultCode.UNAUTHORIZED, message);
        }
    }

    @Override
    public void logout(String token) {
        if (token == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "未提供有效 Token");
        }
        JwtUtils.TokenClaims claims = jwtUtils.parseToken(token);
        authSessionService.remove(claims.tokenId());
    }

    @Override
    public CurrentUserVO profile() {
        return toCurrentUser(SecurityUtils.getCurrentUser());
    }

    private CurrentUserVO toCurrentUser(LoginUser loginUser) {
        return CurrentUserVO.builder()
                .id(loginUser.getUserId())
                .username(loginUser.getUsername())
                .nickname(loginUser.getNickname())
                .avatar(loginUser.getAvatar())
                .roles(new LinkedHashSet<>(loginUser.getRoles()))
                .permissions(new LinkedHashSet<>(loginUser.getPermissions()))
                .build();
    }

    private void saveLoginLog(String username, String ip, String userAgent, int status, String message) {
        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername(username);
        loginLog.setLoginIp(ip);
        loginLog.setUserAgent(truncate(userAgent, 500));
        loginLog.setStatus(status);
        loginLog.setMessage(message);
        loginLog.setLoginTime(LocalDateTime.now());
        loginLogMapper.insert(loginLog);
    }

    private String truncate(String value, int maxLength) {
        return value == null || value.length() <= maxLength ? value : value.substring(0, maxLength);
    }
}
