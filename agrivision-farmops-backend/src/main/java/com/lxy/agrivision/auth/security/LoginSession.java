package com.lxy.agrivision.auth.security;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginSession {

    private String tokenId;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;

    @Builder.Default
    private Set<String> roles = new LinkedHashSet<>();

    @Builder.Default
    private Set<String> permissions = new LinkedHashSet<>();

    private long expiresAt;

    public LoginUser toLoginUser() {
        return LoginUser.builder()
                .userId(userId)
                .username(username)
                .nickname(nickname)
                .avatar(avatar)
                .enabled(true)
                .roles(new LinkedHashSet<>(roles))
                .permissions(new LinkedHashSet<>(permissions))
                .build();
    }
}
