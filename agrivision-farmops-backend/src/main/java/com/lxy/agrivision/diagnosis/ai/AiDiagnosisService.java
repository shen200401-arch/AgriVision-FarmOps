package com.lxy.agrivision.diagnosis.ai;

import com.lxy.agrivision.diagnosis.entity.DiagnosisImage;
import com.lxy.agrivision.diagnosis.entity.DiseaseCategory;

import java.util.List;

/**
 * AI 诊断抽象。后续接入 Python FastAPI 时新增实现即可。
 */
public interface AiDiagnosisService {

    AiDiagnosisResult diagnose(List<DiagnosisImage> images, List<DiseaseCategory> enabledDiseases);
}
