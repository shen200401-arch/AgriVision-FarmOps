package com.lxy.agrivision.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.system.dto.LoginLogPageQuery;
import com.lxy.agrivision.system.dto.OperationLogPageQuery;
import com.lxy.agrivision.system.entity.SysLoginLog;
import com.lxy.agrivision.system.entity.SysOperationLog;
import com.lxy.agrivision.system.mapper.SysLoginLogMapper;
import com.lxy.agrivision.system.mapper.SysOperationLogMapper;
import com.lxy.agrivision.system.service.SysLogService;
import com.lxy.agrivision.system.vo.LoginLogVO;
import com.lxy.agrivision.system.vo.OperationLogVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysLogServiceImpl implements SysLogService {

    private final SysLoginLogMapper loginLogMapper;
    private final SysOperationLogMapper operationLogMapper;

    @Override
    public PageResult<LoginLogVO> pageLoginLogs(LoginLogPageQuery query) {
        LambdaQueryWrapper<SysLoginLog> wrapper = new LambdaQueryWrapper<SysLoginLog>()
                .like(StringUtils.hasText(query.getUsername()), SysLoginLog::getUsername, query.getUsername())
                .eq(query.getStatus() != null, SysLoginLog::getStatus, query.getStatus())
                .ge(query.getStartTime() != null, SysLoginLog::getLoginTime, query.getStartTime())
                .le(query.getEndTime() != null, SysLoginLog::getLoginTime, query.getEndTime())
                .orderByDesc(SysLoginLog::getId);
        Page<SysLoginLog> page = loginLogMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<LoginLogVO> records = page.getRecords().stream().map(this::toLoginLogVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public PageResult<OperationLogVO> pageOperationLogs(OperationLogPageQuery query) {
        LambdaQueryWrapper<SysOperationLog> wrapper = new LambdaQueryWrapper<SysOperationLog>()
                .like(StringUtils.hasText(query.getModule()), SysOperationLog::getModule, query.getModule())
                .like(StringUtils.hasText(query.getOperatorName()), SysOperationLog::getOperatorName, query.getOperatorName())
                .eq(query.getStatus() != null, SysOperationLog::getStatus, query.getStatus())
                .ge(query.getStartTime() != null, SysOperationLog::getOperationTime, query.getStartTime())
                .le(query.getEndTime() != null, SysOperationLog::getOperationTime, query.getEndTime())
                .orderByDesc(SysOperationLog::getId);
        Page<SysOperationLog> page = operationLogMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<OperationLogVO> records = page.getRecords().stream().map(this::toOperationLogVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public void saveOperationLog(SysOperationLog operationLog) {
        operationLogMapper.insert(operationLog);
    }

    private LoginLogVO toLoginLogVO(SysLoginLog log) {
        return LoginLogVO.builder()
                .id(log.getId())
                .username(log.getUsername())
                .loginIp(log.getLoginIp())
                .userAgent(log.getUserAgent())
                .status(log.getStatus())
                .message(log.getMessage())
                .loginTime(log.getLoginTime())
                .build();
    }

    private OperationLogVO toOperationLogVO(SysOperationLog log) {
        return OperationLogVO.builder()
                .id(log.getId())
                .module(log.getModule())
                .operation(log.getOperation())
                .methodName(log.getMethodName())
                .requestMethod(log.getRequestMethod())
                .requestUri(log.getRequestUri())
                .operatorId(log.getOperatorId())
                .operatorName(log.getOperatorName())
                .operationIp(log.getOperationIp())
                .requestParams(log.getRequestParams())
                .resultSummary(log.getResultSummary())
                .status(log.getStatus())
                .errorMessage(log.getErrorMessage())
                .operationTime(log.getOperationTime())
                .costMs(log.getCostMs())
                .build();
    }
}
