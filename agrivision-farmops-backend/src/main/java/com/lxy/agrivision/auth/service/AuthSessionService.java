package com.lxy.agrivision.auth.service;

import com.lxy.agrivision.auth.security.LoginSession;

import java.time.Duration;

public interface AuthSessionService {

    void save(LoginSession session, Duration ttl);

    LoginSession get(String tokenId);

    void remove(String tokenId);

    void removeUserSessions(Long userId);
}
