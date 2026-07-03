package com.lxy.agrivision.common.api;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 平台通用响应码。
 */
@Getter
@RequiredArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未认证或登录已过期"),
    FORBIDDEN(403, "无权访问该资源"),
    NOT_FOUND(404, "请求资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "数据状态冲突"),
    VALIDATION_ERROR(422, "参数校验失败"),
    BUSINESS_ERROR(10000, "业务处理失败"),
    INTERNAL_SERVER_ERROR(500, "系统内部错误");

    private final int code;
    private final String message;
}
