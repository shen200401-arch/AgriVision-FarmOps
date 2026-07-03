package com.lxy.agrivision.system.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.system.dto.LoginLogPageQuery;
import com.lxy.agrivision.system.dto.OperationLogPageQuery;
import com.lxy.agrivision.system.entity.SysOperationLog;
import com.lxy.agrivision.system.vo.LoginLogVO;
import com.lxy.agrivision.system.vo.OperationLogVO;

public interface SysLogService {

    PageResult<LoginLogVO> pageLoginLogs(LoginLogPageQuery query);

    PageResult<OperationLogVO> pageOperationLogs(OperationLogPageQuery query);

    void saveOperationLog(SysOperationLog operationLog);
}
