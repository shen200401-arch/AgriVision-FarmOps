package com.lxy.agrivision.system.vo;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Builder
public class RoleVO {

    private Long id;
    private String roleName;
    private String roleCode;
    private String description;
    private Integer status;
    private Integer sort;
    private List<Long> permissionIds;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
