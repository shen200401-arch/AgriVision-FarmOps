package com.lxy.agrivision.knowledge.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ApplicableGrowthStage {

    SEEDLING("SEEDLING", "幼苗期"),
    VEGETATIVE("VEGETATIVE", "营养生长期"),
    FLOWERING("FLOWERING", "开花期"),
    FRUITING("FRUITING", "结果期"),
    RIPENING("RIPENING", "成熟期"),
    WHOLE_PERIOD("WHOLE_PERIOD", "全生育期");

    private final String code;
    private final String label;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }
}
