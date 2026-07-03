package com.lxy.agrivision.diagnosis.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface DiagnosisFileStorageService {

    StoredDiagnosisFile store(MultipartFile file);

    Resource load(String fileName);

    String detectContentType(String fileName);

    void delete(String fileName);
}
