package com.lxy.agrivision.farm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum CropBatchStatus {

    PLANNED("PLANNED", "计划中"),
    GROWING("GROWING", "种植中"),
    HARVESTED("HARVESTED", "已采收"),
    TERMINATED("TERMINATED", "已终止");

    private final String code;
    private final String description;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }
}
