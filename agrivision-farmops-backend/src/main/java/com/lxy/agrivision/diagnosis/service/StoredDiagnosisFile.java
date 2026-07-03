package com.lxy.agrivision.diagnosis.service;

public record StoredDiagnosisFile(
        String originalName,
        String fileName,
        String filePath,
        String fileUrl,
        long fileSize,
        String contentType
) {
}
