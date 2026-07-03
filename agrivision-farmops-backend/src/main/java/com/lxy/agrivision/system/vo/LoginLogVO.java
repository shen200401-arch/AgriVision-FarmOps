package com.lxy.agrivision.system.vo;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class LoginLogVO {

    private Long id;
    private String username;
    private String loginIp;
    private String userAgent;
    private Integer status;
    private String message;
    private LocalDateTime loginTime;
}
