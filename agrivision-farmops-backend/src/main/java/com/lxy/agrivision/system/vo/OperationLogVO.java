package com.lxy.agrivision.system.vo;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class OperationLogVO {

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
