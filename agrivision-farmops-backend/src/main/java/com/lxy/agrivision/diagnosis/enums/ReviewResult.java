package com.lxy.agrivision.diagnosis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ReviewResult {

    PASSED("PASSED", "审核通过"),
    REJECTED("REJECTED", "审核驳回"),
    CORRECTED("CORRECTED", "人工修正");

    private final String code;
    private final String description;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(value -> value.code.equals(code));
    }
}
