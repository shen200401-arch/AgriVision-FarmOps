package com.lxy.agrivision.diagnosis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum SeverityLevel {

    LOW("LOW", "轻度"),
    MEDIUM("MEDIUM", "中度"),
    HIGH("HIGH", "重度"),
    CRITICAL("CRITICAL", "严重");

    private final String code;
    private final String description;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(value -> value.code.equals(code));
    }
}
