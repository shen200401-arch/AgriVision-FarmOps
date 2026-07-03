package com.lxy.agrivision.workorder.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum WorkOrderType {
    DISEASE_CONTROL("DISEASE_CONTROL", "病害防治"),
    IRRIGATION("IRRIGATION", "灌溉"),
    FERTILIZATION("FERTILIZATION", "施肥"),
    PRUNING("PRUNING", "整枝修剪"),
    HARVEST("HARVEST", "采收"),
    INSPECTION("INSPECTION", "巡检"),
    OTHER("OTHER", "其他");

    private final String code;
    private final String label;

    public static boolean isValid(String value) {
        return Arrays.stream(values()).anyMatch(type -> type.code.equals(value));
    }
}
