package com.lxy.agrivision.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PermissionCreateRequest {

    @Min(value = 0, message = "父权限ID不能小于 0")
    private Long parentId = 0L;

    @NotBlank(message = "权限名称不能为空")
    @Size(max = 80, message = "权限名称长度不能超过 80")
    private String permissionName;

    @NotBlank(message = "权限标识不能为空")
    @Size(max = 100, message = "权限标识长度不能超过 100")
    private String permissionCode;

    @NotBlank(message = "权限类型不能为空")
    @Pattern(regexp = "DIRECTORY|MENU|BUTTON|API", message = "权限类型不正确")
    private String permissionType;

    @Size(max = 200, message = "路径长度不能超过 200")
    private String path;

    @Pattern(regexp = "GET|POST|PUT|PATCH|DELETE|OPTIONS|", message = "HTTP 方法不正确")
    private String httpMethod;

    @Size(max = 100, message = "图标长度不能超过 100")
    private String icon;

    private Integer sort = 0;

    @Min(value = 0, message = "状态只能为 0 或 1")
    @Max(value = 1, message = "状态只能为 0 或 1")
    private Integer status = 1;
}
