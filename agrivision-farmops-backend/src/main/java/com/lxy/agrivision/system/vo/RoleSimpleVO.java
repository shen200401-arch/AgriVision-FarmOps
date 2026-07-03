package com.lxy.agrivision.system.vo;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class RoleSimpleVO {

    private Long id;
    private String roleName;
    private String roleCode;
}
