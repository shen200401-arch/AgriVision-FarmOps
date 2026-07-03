package com.lxy.agrivision.diagnosis.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.diagnosis.dto.DiagnosisCorrectionRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisRecordPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiagnosisReviewRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisUploadRequest;
import com.lxy.agrivision.diagnosis.vo.DiagnosisDetailVO;
import com.lxy.agrivision.diagnosis.vo.DiagnosisRecordVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DiagnosisRecordService {

    Long uploadAndDiagnose(DiagnosisUploadRequest request, List<MultipartFile> files);

    PageResult<DiagnosisRecordVO> page(DiagnosisRecordPageQuery query);

    DiagnosisDetailVO getDetail(Long id);

    void delete(Long id);

    void review(Long id, DiagnosisReviewRequest request);

    void correct(Long id, DiagnosisCorrectionRequest request);
}
