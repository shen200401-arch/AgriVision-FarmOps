package com.lxy.agrivision.diagnosis.vo;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class DiagnosisImageVO {

    private Long id;
    private String originalName;
    private String fileName;
    private String fileUrl;
    private Long fileSize;
    private String contentType;
    private LocalDateTime createTime;
}
