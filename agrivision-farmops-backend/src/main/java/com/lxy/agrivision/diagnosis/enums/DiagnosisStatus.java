package com.lxy.agrivision.diagnosis.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

@Getter
@RequiredArgsConstructor
public enum DiagnosisStatus {

    UPLOADED("UPLOADED", "已上传"),
    AI_FINISHED("AI_FINISHED", "AI识别完成"),
    REVIEW_PENDING("REVIEW_PENDING", "待专家审核"),
    REVIEW_PASSED("REVIEW_PASSED", "审核通过"),
    REVIEW_REJECTED("REVIEW_REJECTED", "审核驳回");

    private final String code;
    private final String description;

    public static boolean isValid(String code) {
        return code != null && Arrays.stream(values()).anyMatch(value -> value.code.equals(code));
    }
}
