package com.lxy.agrivision.workorder.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum WorkOrderSourceType {
    MANUAL("MANUAL", "手工创建"),
    DIAGNOSIS("DIAGNOSIS", "诊断派生");

    private final String code;
    private final String label;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.code.equals(value));
    }
}
