package com.lxy.agrivision.diagnosis.service.impl;

import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.config.DiagnosisFileProperties;
import com.lxy.agrivision.diagnosis.service.DiagnosisFileStorageService;
import com.lxy.agrivision.diagnosis.service.StoredDiagnosisFile;
import com.lxy.agrivision.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocalDiagnosisFileStorageService implements DiagnosisFileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Map<String, Set<String>> ALLOWED_CONTENT_TYPES = Map.of(
            "jpg", Set.of("image/jpeg", "image/jpg"),
            "jpeg", Set.of("image/jpeg", "image/jpg"),
            "png", Set.of("image/png"),
            "webp", Set.of("image/webp")
    );

    private final DiagnosisFileProperties properties;
    private Path uploadRoot;

    @PostConstruct
    public void initialize() {
        Path configured = Paths.get(properties.getDiagnosisUploadDir());
        uploadRoot = (configured.isAbsolute() ? configured : Paths.get(System.getProperty("user.dir")).resolve(configured))
                .toAbsolutePath().normalize();
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException exception) {
            throw new IllegalStateException("无法创建诊断图片目录: " + uploadRoot, exception);
        }
    }

    @Override
    public StoredDiagnosisFile store(MultipartFile file) {
        validate(file);
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        String extension = extensionOf(originalName);
        String fileName = UUID.randomUUID() + "." + extension;
        Path target = safeResolve(fileName);
        try {
            file.transferTo(target);
            String contentType = normalizeContentType(file.getContentType(), extension);
            return new StoredDiagnosisFile(
                    originalName,
                    fileName,
                    target.toString(),
                    properties.getDiagnosisPublicPath() + "/" + fileName,
                    file.getSize(),
                    contentType
            );
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "诊断图片保存失败");
        }
    }

    @Override
    public Resource load(String fileName) {
        validateStoredFileName(fileName);
        Path path = safeResolve(fileName);
        if (!Files.isRegularFile(path)) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断图片不存在");
        }
        try {
            return new UrlResource(path.toUri());
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.INTERNAL_SERVER_ERROR, "诊断图片读取失败");
        }
    }

    @Override
    public String detectContentType(String fileName) {
        String extension = extensionOf(fileName);
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }

    @Override
    public void delete(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return;
        }
        try {
            validateStoredFileName(fileName);
            Files.deleteIfExists(safeResolve(fileName));
        } catch (Exception exception) {
            log.warn("Failed to delete diagnosis image: {}", fileName, exception);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "上传图片不能为空");
        }
        if (file.getSize() > properties.getMaxDiagnosisFileSize()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "单张图片不能超过 10MB");
        }
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        if (!StringUtils.hasText(originalName) || originalName.contains("..")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件名不合法");
        }
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "仅支持 jpg、jpeg、png、webp 图片");
        }
        String contentType = file.getContentType() == null
                ? "" : file.getContentType().toLowerCase(Locale.ROOT);
        if (!ALLOWED_CONTENT_TYPES.get(extension).contains(contentType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片扩展名与 Content-Type 不匹配");
        }
        if (!hasValidSignature(file, extension)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件内容格式不正确");
        }
    }

    private boolean hasValidSignature(MultipartFile file, String extension) {
        byte[] header = new byte[12];
        int length;
        try (InputStream inputStream = file.getInputStream()) {
            length = inputStream.read(header);
        } catch (IOException exception) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "无法读取上传图片");
        }
        return switch (extension) {
            case "jpg", "jpeg" -> length >= 3
                    && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8 && (header[2] & 0xFF) == 0xFF;
            case "png" -> length >= 8
                    && (header[0] & 0xFF) == 0x89 && header[1] == 0x50 && header[2] == 0x4E && header[3] == 0x47
                    && header[4] == 0x0D && header[5] == 0x0A && header[6] == 0x1A && header[7] == 0x0A;
            case "webp" -> length >= 12
                    && header[0] == 'R' && header[1] == 'I' && header[2] == 'F' && header[3] == 'F'
                    && header[8] == 'W' && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            default -> false;
        };
    }

    private String normalizeContentType(String contentType, String extension) {
        return StringUtils.hasText(contentType)
                ? contentType.toLowerCase(Locale.ROOT)
                : detectContentType("file." + extension);
    }

    private String extensionOf(String fileName) {
        String extension = StringUtils.getFilenameExtension(fileName);
        return extension == null ? "" : extension.toLowerCase(Locale.ROOT);
    }

    private void validateStoredFileName(String fileName) {
        if (!StringUtils.hasText(fileName)
                || !fileName.matches("^[0-9a-fA-F-]{36}\\.(jpg|jpeg|png|webp)$")) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件名不合法");
        }
    }

    private Path safeResolve(String fileName) {
        Path target = uploadRoot.resolve(fileName).normalize();
        if (!target.startsWith(uploadRoot)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "图片文件路径不合法");
        }
        return target;
    }
}
