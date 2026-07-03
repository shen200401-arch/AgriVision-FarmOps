package com.lxy.agrivision.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@TableName("sys_operation_log")
public class SysOperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;
    private String module;
    private String operation;
    private String methodName;
    private String requestMethod;
    private String requestUri;
    private Long operatorId;
    private String operatorName;
    private String operationIp;
    private String requestParams;
    private String resultSummary;
    private Integer status;
    private String errorMessage;
    private LocalDateTime operationTime;
    private Long costMs;
}
