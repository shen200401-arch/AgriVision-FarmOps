package com.lxy.agrivision.system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
public class RolePermissionAssignRequest {

    @NotNull(message = "权限集合不能为空")
    private Set<Long> permissionIds = new LinkedHashSet<>();
}
