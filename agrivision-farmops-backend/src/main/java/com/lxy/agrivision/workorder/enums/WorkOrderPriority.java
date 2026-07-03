package com.lxy.agrivision.workorder.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum WorkOrderPriority {
    LOW("LOW", "低"),
    MEDIUM("MEDIUM", "中"),
    HIGH("HIGH", "高"),
    URGENT("URGENT", "紧急");

    private final String code;
    private final String label;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(priority -> priority.code.equals(value));
    }
}
