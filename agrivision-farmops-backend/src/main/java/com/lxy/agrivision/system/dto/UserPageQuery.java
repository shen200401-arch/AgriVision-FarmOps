package com.lxy.agrivision.system.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserPageQuery extends PageQuery {

    private String username;
    private String nickname;
    private Integer status;
}
