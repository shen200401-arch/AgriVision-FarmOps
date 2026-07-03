package com.lxy.agrivision.diagnosis.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.file")
public class DiagnosisFileProperties {

    private String diagnosisUploadDir = "uploads/diagnosis";
    private String diagnosisPublicPath = "/api/files/diagnosis";
    private long maxDiagnosisFileSize = 10 * 1024 * 1024L;
    private int maxDiagnosisFileCount = 5;
}
