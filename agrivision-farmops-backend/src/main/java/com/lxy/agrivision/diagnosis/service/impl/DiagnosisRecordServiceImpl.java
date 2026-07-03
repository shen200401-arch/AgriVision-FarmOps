package com.lxy.agrivision.diagnosis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.auth.utils.SecurityUtils;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.ai.AiDiagnosisResult;
import com.lxy.agrivision.diagnosis.ai.AiDiagnosisService;
import com.lxy.agrivision.diagnosis.config.DiagnosisFileProperties;
import com.lxy.agrivision.diagnosis.dto.DiagnosisCorrectionRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisRecordPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiagnosisReviewRequest;
import com.lxy.agrivision.diagnosis.dto.DiagnosisUploadRequest;
import com.lxy.agrivision.diagnosis.entity.DiagnosisImage;
import com.lxy.agrivision.diagnosis.entity.DiagnosisRecord;
import com.lxy.agrivision.diagnosis.entity.DiagnosisReview;
import com.lxy.agrivision.diagnosis.entity.DiseaseCategory;
import com.lxy.agrivision.diagnosis.enums.DiagnosisStatus;
import com.lxy.agrivision.diagnosis.enums.ReviewResult;
import com.lxy.agrivision.diagnosis.enums.SeverityLevel;
import com.lxy.agrivision.diagnosis.mapper.DiagnosisImageMapper;
import com.lxy.agrivision.diagnosis.mapper.DiagnosisRecordMapper;
import com.lxy.agrivision.diagnosis.mapper.DiagnosisReviewMapper;
import com.lxy.agrivision.diagnosis.mapper.DiseaseCategoryMapper;
import com.lxy.agrivision.diagnosis.service.DiagnosisFileStorageService;
import com.lxy.agrivision.diagnosis.service.DiagnosisRecordService;
import com.lxy.agrivision.diagnosis.service.StoredDiagnosisFile;
import com.lxy.agrivision.diagnosis.vo.DiagnosisDetailVO;
import com.lxy.agrivision.diagnosis.vo.DiagnosisImageVO;
import com.lxy.agrivision.diagnosis.vo.DiagnosisRecordVO;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.entity.CropBatch;
import com.lxy.agrivision.farm.mapper.CropBatchMapper;
import com.lxy.agrivision.farm.service.FarmRelationValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class DiagnosisRecordServiceImpl implements DiagnosisRecordService {

    private static final DateTimeFormatter RECORD_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final DiagnosisRecordMapper recordMapper;
    private final DiagnosisImageMapper imageMapper;
    private final DiagnosisReviewMapper reviewMapper;
    private final DiseaseCategoryMapper diseaseCategoryMapper;
    private final CropBatchMapper cropBatchMapper;
    private final FarmRelationValidator relationValidator;
    private final DiagnosisFileStorageService fileStorageService;
    private final AiDiagnosisService aiDiagnosisService;
    private final DiagnosisFileProperties fileProperties;

    @Override
    @Transactional
    public Long uploadAndDiagnose(DiagnosisUploadRequest request, List<MultipartFile> files) {
        validateFiles(files);
        validateProductionArea(request);
        List<String> storedFileNames = new ArrayList<>();
        try {
            DiagnosisRecord record = new DiagnosisRecord();
            record.setRecordNo(generateRecordNo());
            record.setFarmId(request.getFarmId());
            record.setGreenhouseId(request.getGreenhouseId());
            record.setPlotId(request.getPlotId());
            record.setCropBatchId(request.getCropBatchId());
            record.setUploaderId(SecurityUtils.getCurrentUserId());
            record.setStatus(DiagnosisStatus.UPLOADED.getCode());
            record.setRemark(trimToNull(request.getRemark()));
            recordMapper.insert(record);

            List<DiagnosisImage> images = new ArrayList<>();
            for (MultipartFile file : files) {
                StoredDiagnosisFile stored = fileStorageService.store(file);
                storedFileNames.add(stored.fileName());
                DiagnosisImage image = new DiagnosisImage();
                image.setRecordId(record.getId());
                image.setOriginalName(stored.originalName());
                image.setFileName(stored.fileName());
                image.setFilePath(stored.filePath());
                image.setFileUrl(stored.fileUrl());
                image.setFileSize(stored.fileSize());
                image.setContentType(stored.contentType());
                imageMapper.insert(image);
                images.add(image);
            }

            List<DiseaseCategory> enabledDiseases = diseaseCategoryMapper.selectList(
                    new LambdaQueryWrapper<DiseaseCategory>()
                            .eq(DiseaseCategory::getStatus, 1)
                            .orderByAsc(DiseaseCategory::getSortOrder)
                            .orderByAsc(DiseaseCategory::getId));
            AiDiagnosisResult aiResult = aiDiagnosisService.diagnose(images, enabledDiseases);
            record.setAiDiseaseId(aiResult.diseaseId());
            record.setAiDiseaseName(aiResult.diseaseName());
            record.setAiConfidence(aiResult.confidence());
            record.setAiSeverity(aiResult.severity());
            record.setAiSuggestion(aiResult.suggestion());
            record.setStatus(DiagnosisStatus.REVIEW_PENDING.getCode());
            recordMapper.updateById(record);
            return record.getId();
        } catch (RuntimeException exception) {
            storedFileNames.forEach(fileStorageService::delete);
            throw exception;
        }
    }

    @Override
    public PageResult<DiagnosisRecordVO> page(DiagnosisRecordPageQuery query) {
        normalizeAndValidateQuery(query);
        Page<DiagnosisRecordVO> page = recordMapper.selectPageVO(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    public DiagnosisDetailVO getDetail(Long id) {
        DiagnosisDetailVO detail = recordMapper.selectDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断记录不存在");
        }
        List<DiagnosisImageVO> images = imageMapper.selectList(new LambdaQueryWrapper<DiagnosisImage>()
                        .eq(DiagnosisImage::getRecordId, id)
                        .orderByAsc(DiagnosisImage::getId))
                .stream().map(this::toImageVO).toList();
        detail.setImages(images);
        detail.setReviews(reviewMapper.selectByRecordId(id));
        return detail;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        List<DiagnosisImage> images = imageMapper.selectList(new LambdaQueryWrapper<DiagnosisImage>()
                .eq(DiagnosisImage::getRecordId, id));
        reviewMapper.delete(new LambdaQueryWrapper<DiagnosisReview>().eq(DiagnosisReview::getRecordId, id));
        imageMapper.delete(new LambdaQueryWrapper<DiagnosisImage>().eq(DiagnosisImage::getRecordId, id));
        recordMapper.deleteById(id);
        deleteFilesAfterCommit(images.stream().map(DiagnosisImage::getFileName).toList());
    }

    @Override
    @Transactional
    public void review(Long id, DiagnosisReviewRequest request) {
        DiagnosisRecord record = getRequired(id);
        if (!DiagnosisStatus.REVIEW_PENDING.getCode().equals(record.getStatus())
                && !DiagnosisStatus.REVIEW_REJECTED.getCode().equals(record.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "当前诊断状态不允许审核");
        }
        String reviewResult = normalize(request.getReviewResult());
        if (!ReviewResult.PASSED.getCode().equals(reviewResult)
                && !ReviewResult.REJECTED.getCode().equals(reviewResult)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "审核结果仅支持 PASSED 或 REJECTED");
        }

        DiagnosisReview review = new DiagnosisReview();
        review.setRecordId(id);
        review.setReviewerId(SecurityUtils.getCurrentUserId());
        review.setReviewResult(reviewResult);
        review.setReviewComment(trimToNull(request.getReviewComment()));
        review.setReviewTime(LocalDateTime.now());

        if (ReviewResult.REJECTED.getCode().equals(reviewResult)) {
            if (!StringUtils.hasText(request.getReviewComment())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "审核驳回时必须填写原因");
            }
            clearFinalResult(record);
            record.setStatus(DiagnosisStatus.REVIEW_REJECTED.getCode());
        } else {
            DiseaseCategory confirmedDisease = request.getCorrectedDiseaseId() == null
                    ? getRequiredDisease(record.getAiDiseaseId(), false)
                    : getRequiredDisease(request.getCorrectedDiseaseId(), true);
            String severity = StringUtils.hasText(request.getCorrectedSeverity())
                    ? normalize(request.getCorrectedSeverity()) : record.getAiSeverity();
            validateSeverity(severity);
            String suggestion = StringUtils.hasText(request.getCorrectedSuggestion())
                    ? request.getCorrectedSuggestion().trim() : record.getAiSuggestion();
            applyFinalResult(record, confirmedDisease, severity, suggestion);
            review.setCorrectedDiseaseId(confirmedDisease.getId());
            review.setCorrectedDiseaseName(confirmedDisease.getDiseaseName());
            review.setCorrectedSeverity(severity);
            review.setCorrectedSuggestion(suggestion);
            record.setStatus(DiagnosisStatus.REVIEW_PASSED.getCode());
        }
        reviewMapper.insert(review);
        recordMapper.updateById(record);
    }

    @Override
    @Transactional
    public void correct(Long id, DiagnosisCorrectionRequest request) {
        DiagnosisRecord record = getRequired(id);
        DiseaseCategory disease = getRequiredDisease(request.getDiseaseId(), true);
        String severity = normalize(request.getSeverity());
        validateSeverity(severity);
        String suggestion = request.getSuggestion().trim();
        applyFinalResult(record, disease, severity, suggestion);
        record.setStatus(DiagnosisStatus.REVIEW_PASSED.getCode());

        DiagnosisReview review = new DiagnosisReview();
        review.setRecordId(id);
        review.setReviewerId(SecurityUtils.getCurrentUserId());
        review.setReviewResult(ReviewResult.CORRECTED.getCode());
        review.setCorrectedDiseaseId(disease.getId());
        review.setCorrectedDiseaseName(disease.getDiseaseName());
        review.setCorrectedSeverity(severity);
        review.setCorrectedSuggestion(suggestion);
        review.setReviewComment(trimToNull(request.getComment()));
        review.setReviewTime(LocalDateTime.now());
        reviewMapper.insert(review);
        recordMapper.updateById(record);
    }

    private void validateFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "至少上传一张诊断图片");
        }
        if (files.size() > fileProperties.getMaxDiagnosisFileCount()) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "单次最多上传 " + fileProperties.getMaxDiagnosisFileCount() + " 张图片");
        }
    }

    private void validateProductionArea(DiagnosisUploadRequest request) {
        relationValidator.requireEnabledFarm(request.getFarmId());
        relationValidator.requireEnabledGreenhouse(request.getGreenhouseId(), request.getFarmId());
        relationValidator.requireEnabledPlot(request.getPlotId(), request.getFarmId(), request.getGreenhouseId());
        if (request.getCropBatchId() != null) {
            CropBatch batch = cropBatchMapper.selectById(request.getCropBatchId());
            if (batch == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "作物批次不存在");
            }
            if (!batch.getFarmId().equals(request.getFarmId())
                    || !batch.getGreenhouseId().equals(request.getGreenhouseId())
                    || !batch.getPlotId().equals(request.getPlotId())) {
                throw new BusinessException(ResultCode.CONFLICT, "作物批次与所选农场、温室、地块关系不一致");
            }
        }
    }

    private DiagnosisRecord getRequired(Long id) {
        DiagnosisRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断记录不存在");
        }
        return record;
    }

    private DiseaseCategory getRequiredDisease(Long id, boolean requireEnabled) {
        DiseaseCategory disease = id == null ? null : diseaseCategoryMapper.selectById(id);
        if (disease == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "病害类别不存在");
        }
        if (requireEnabled && !Integer.valueOf(1).equals(disease.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "病害类别已禁用");
        }
        return disease;
    }

    private void normalizeAndValidateQuery(DiagnosisRecordPageQuery query) {
        if (StringUtils.hasText(query.getSeverity())) {
            query.setSeverity(normalize(query.getSeverity()));
            validateSeverity(query.getSeverity());
        }
        if (StringUtils.hasText(query.getStatus())) {
            query.setStatus(normalize(query.getStatus()));
            if (!DiagnosisStatus.isValid(query.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "诊断状态参数不正确");
            }
        }
        if (query.getStartTime() != null && query.getEndTime() != null
                && query.getEndTime().isBefore(query.getStartTime())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "结束时间不能早于开始时间");
        }
    }

    private void validateSeverity(String severity) {
        if (!SeverityLevel.isValid(severity)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "严重程度仅支持 LOW、MEDIUM、HIGH、CRITICAL");
        }
    }

    private void applyFinalResult(DiagnosisRecord record, DiseaseCategory disease,
                                  String severity, String suggestion) {
        record.setFinalDiseaseId(disease.getId());
        record.setFinalDiseaseName(disease.getDiseaseName());
        record.setFinalSeverity(severity);
        record.setFinalSuggestion(suggestion);
    }

    private void clearFinalResult(DiagnosisRecord record) {
        record.setFinalDiseaseId(null);
        record.setFinalDiseaseName(null);
        record.setFinalSeverity(null);
        record.setFinalSuggestion(null);
    }

    private DiagnosisImageVO toImageVO(DiagnosisImage image) {
        return DiagnosisImageVO.builder()
                .id(image.getId()).originalName(image.getOriginalName())
                .fileName(image.getFileName()).fileUrl(image.getFileUrl())
                .fileSize(image.getFileSize()).contentType(image.getContentType())
                .createTime(image.getCreateTime()).build();
    }

    private void deleteFilesAfterCommit(List<String> fileNames) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    fileNames.forEach(fileStorageService::delete);
                }
            });
        } else {
            fileNames.forEach(fileStorageService::delete);
        }
    }

    private String generateRecordNo() {
        int suffix = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "DG" + LocalDateTime.now().format(RECORD_TIME_FORMAT) + suffix;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
