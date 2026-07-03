package com.lxy.agrivision.diagnosis.ai;

import java.math.BigDecimal;

public record AiDiagnosisResult(
        Long diseaseId,
        String diseaseName,
        BigDecimal confidence,
        String severity,
        String suggestion
) {
}
