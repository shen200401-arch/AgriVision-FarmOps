package com.lxy.agrivision.diagnosis.ai;

import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.entity.DiagnosisImage;
import com.lxy.agrivision.diagnosis.entity.DiseaseCategory;
import com.lxy.agrivision.exception.BusinessException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class MockAiDiagnosisService implements AiDiagnosisService {

    @Override
    public AiDiagnosisResult diagnose(List<DiagnosisImage> images, List<DiseaseCategory> enabledDiseases) {
        if (enabledDiseases == null || enabledDiseases.isEmpty()) {
            throw new BusinessException(ResultCode.CONFLICT, "没有可用的病害类别，无法执行 AI 诊断");
        }
        int hash = images.stream()
                .map(DiagnosisImage::getFileName)
                .filter(name -> name != null)
                .mapToInt(String::hashCode)
                .reduce(17, (left, right) -> 31 * left + right);
        DiseaseCategory selected = enabledDiseases.get(Math.floorMod(hash, enabledDiseases.size()));
        BigDecimal confidence = BigDecimal.valueOf(0.80 + Math.floorMod(hash, 1900) / 10000.0)
                .setScale(4, RoundingMode.HALF_UP);
        return new AiDiagnosisResult(
                selected.getId(),
                selected.getDiseaseName(),
                confidence,
                selected.getSeverityLevel(),
                selected.getPreventionAdvice()
        );
    }
}
