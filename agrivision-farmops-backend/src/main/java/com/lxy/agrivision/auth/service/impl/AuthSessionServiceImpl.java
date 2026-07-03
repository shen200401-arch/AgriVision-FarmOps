package com.lxy.agrivision.auth.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lxy.agrivision.auth.config.AuthProperties;
import com.lxy.agrivision.auth.security.LoginSession;
import com.lxy.agrivision.auth.service.AuthSessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthSessionServiceImpl implements AuthSessionService {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AuthProperties authProperties;

    @Override
    public void save(LoginSession session, Duration ttl) {
        try {
            String sessionKey = sessionKey(session.getTokenId());
            String userSessionsKey = userSessionsKey(session.getUserId());
            stringRedisTemplate.opsForValue().set(sessionKey, objectMapper.writeValueAsString(session), ttl);
            stringRedisTemplate.opsForSet().add(userSessionsKey, session.getTokenId());
            stringRedisTemplate.expire(userSessionsKey, ttl);
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("登录状态序列化失败", exception);
        }
    }

    @Override
    public LoginSession get(String tokenId) {
        String value = stringRedisTemplate.opsForValue().get(sessionKey(tokenId));
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.readValue(value, LoginSession.class);
        } catch (JsonProcessingException exception) {
            log.warn("Invalid login session in Redis, tokenId={}", tokenId, exception);
            stringRedisTemplate.delete(sessionKey(tokenId));
            return null;
        }
    }

    @Override
    public void remove(String tokenId) {
        LoginSession session = get(tokenId);
        stringRedisTemplate.delete(sessionKey(tokenId));
        if (session != null) {
            stringRedisTemplate.opsForSet().remove(userSessionsKey(session.getUserId()), tokenId);
        }
    }

    @Override
    public void removeUserSessions(Long userId) {
        String userSessionsKey = userSessionsKey(userId);
        Set<String> tokenIds = stringRedisTemplate.opsForSet().members(userSessionsKey);
        if (tokenIds != null && !tokenIds.isEmpty()) {
            stringRedisTemplate.delete(tokenIds.stream().map(this::sessionKey).toList());
        }
        stringRedisTemplate.delete(userSessionsKey);
    }

    private String sessionKey(String tokenId) {
        return authProperties.getRedisSessionPrefix() + tokenId;
    }

    private String userSessionsKey(Long userId) {
        return authProperties.getRedisUserSessionPrefix() + userId;
    }
}
