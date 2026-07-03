package com.lxy.agrivision.auth.service;

import com.lxy.agrivision.auth.dto.LoginRequest;
import com.lxy.agrivision.auth.vo.CurrentUserVO;
import com.lxy.agrivision.auth.vo.LoginResultVO;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    LoginResultVO login(LoginRequest request, HttpServletRequest httpServletRequest);

    void logout(String token);

    CurrentUserVO profile();
}
