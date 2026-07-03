package com.lxy.agrivision.knowledge.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum ArticleSourceType {

    EXPERT("EXPERT", "专家经验"),
    EXTENSION("EXTENSION", "农业推广资料"),
    RESEARCH("RESEARCH", "科研文献"),
    PLATFORM("PLATFORM", "平台沉淀");

    private final String code;
    private final String label;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(item -> item.code.equals(code));
    }
}
