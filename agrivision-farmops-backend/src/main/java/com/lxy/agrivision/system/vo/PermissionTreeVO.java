package com.lxy.agrivision.system.vo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
public class PermissionTreeVO {

    private Long id;
    private Long parentId;
    private String permissionName;
    private String permissionCode;
    private String permissionType;
    private String path;
    private String httpMethod;
    private String icon;
    private Integer sort;
    private Integer status;

    @Builder.Default
    private List<PermissionTreeVO> children = new ArrayList<>();
}
