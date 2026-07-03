package com.lxy.agrivision.auth.controller;

import com.lxy.agrivision.auth.dto.LoginRequest;
import com.lxy.agrivision.auth.service.AuthService;
import com.lxy.agrivision.auth.utils.JwtUtils;
import com.lxy.agrivision.auth.vo.CurrentUserVO;
import com.lxy.agrivision.auth.vo.LoginResultVO;
import com.lxy.agrivision.common.api.Result;
import com.lxy.agrivision.common.annotation.OperationLogRecord;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResultVO> login(@Valid @RequestBody LoginRequest request,
                                       HttpServletRequest httpServletRequest) {
        return Result.success(authService.login(request, httpServletRequest));
    }

    @Operation(summary = "退出登录", security = @SecurityRequirement(name = "bearerAuth"))
    @OperationLogRecord(module = "认证管理", operation = "退出登录")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        authService.logout(jwtUtils.resolveToken(authorization));
        return Result.success();
    }

    @Operation(summary = "获取当前登录用户", security = @SecurityRequirement(name = "bearerAuth"))
    @GetMapping("/profile")
    public Result<CurrentUserVO> profile() {
        return Result.success(authService.profile());
    }
}
