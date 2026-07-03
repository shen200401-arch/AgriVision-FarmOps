package com.lxy.agrivision.diagnosis.vo;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class DiagnosisDetailVO extends DiagnosisRecordVO {

    private List<DiagnosisImageVO> images;
    private List<DiagnosisReviewVO> reviews;
}
