package com.lxy.agrivision.auth.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class LoginResultVO {

    private String token;
    private String tokenType;
    private long expiresIn;
    private CurrentUserVO user;
}
