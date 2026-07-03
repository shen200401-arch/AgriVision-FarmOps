package com.lxy.agrivision.farm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum EnableStatus {

    DISABLED(0, "禁用"),
    ENABLED(1, "启用");

    private final int code;
    private final String description;

    public static boolean isValid(Integer code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code == code);
    }
}
