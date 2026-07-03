package com.lxy.agrivision.farm.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum CropGrowthStage {

    SEEDLING("SEEDLING", "幼苗期"),
    VEGETATIVE("VEGETATIVE", "营养生长期"),
    FLOWERING("FLOWERING", "开花期"),
    FRUITING("FRUITING", "结果期"),
    RIPENING("RIPENING", "成熟期"),
    HARVESTED("HARVESTED", "采收期");

    private final String code;
    private final String description;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }
}
