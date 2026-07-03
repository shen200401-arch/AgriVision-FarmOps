package com.lxy.agrivision.system.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.system.dto.UserCreateRequest;
import com.lxy.agrivision.system.dto.UserPageQuery;
import com.lxy.agrivision.system.dto.UserStatusRequest;
import com.lxy.agrivision.system.dto.UserUpdateRequest;
import com.lxy.agrivision.system.vo.UserVO;

public interface SysUserService {

    PageResult<UserVO> page(UserPageQuery query);

    UserVO getDetail(Long id);

    Long create(UserCreateRequest request);

    void update(Long id, UserUpdateRequest request);

    void delete(Long id);

    void updateStatus(Long id, UserStatusRequest request);
}
