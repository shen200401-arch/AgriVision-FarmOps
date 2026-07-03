package com.lxy.agrivision.system.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RolePageQuery extends PageQuery {

    private String roleName;
    private String roleCode;
    private Integer status;
}
