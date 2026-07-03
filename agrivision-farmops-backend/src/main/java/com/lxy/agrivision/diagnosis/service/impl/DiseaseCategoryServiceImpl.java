package com.lxy.agrivision.diagnosis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategoryPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategorySaveRequest;
import com.lxy.agrivision.diagnosis.dto.DiseaseStatusRequest;
import com.lxy.agrivision.diagnosis.entity.DiseaseCategory;
import com.lxy.agrivision.diagnosis.enums.SeverityLevel;
import com.lxy.agrivision.diagnosis.mapper.DiseaseCategoryMapper;
import com.lxy.agrivision.diagnosis.service.DiseaseCategoryService;
import com.lxy.agrivision.diagnosis.vo.DiseaseCategoryVO;
import com.lxy.agrivision.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class DiseaseCategoryServiceImpl implements DiseaseCategoryService {

    private final DiseaseCategoryMapper diseaseCategoryMapper;

    @Override
    public PageResult<DiseaseCategoryVO> page(DiseaseCategoryPageQuery query) {
        normalizeQuery(query);
        LambdaQueryWrapper<DiseaseCategory> wrapper = new LambdaQueryWrapper<DiseaseCategory>()
                .and(StringUtils.hasText(query.getKeyword()), item -> item
                        .like(DiseaseCategory::getDiseaseName, query.getKeyword())
                        .or().like(DiseaseCategory::getDiseaseCode, query.getKeyword()))
                .eq(StringUtils.hasText(query.getDiseaseType()), DiseaseCategory::getDiseaseType, query.getDiseaseType())
                .eq(StringUtils.hasText(query.getSeverityLevel()), DiseaseCategory::getSeverityLevel, query.getSeverityLevel())
                .eq(query.getStatus() != null, DiseaseCategory::getStatus, query.getStatus())
                .orderByAsc(DiseaseCategory::getSortOrder)
                .orderByAsc(DiseaseCategory::getId);
        Page<DiseaseCategory> page = diseaseCategoryMapper.selectPage(
                new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<DiseaseCategoryVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public DiseaseCategoryVO getDetail(Long id) {
        return toVO(getRequired(id));
    }

    @Override
    @Transactional
    public Long create(DiseaseCategorySaveRequest request) {
        normalizeAndValidate(request);
        ensureCodeUnique(request.getDiseaseCode(), null);
        DiseaseCategory category = new DiseaseCategory();
        apply(category, request);
        diseaseCategoryMapper.insert(category);
        return category.getId();
    }

    @Override
    @Transactional
    public void update(Long id, DiseaseCategorySaveRequest request) {
        DiseaseCategory category = getRequired(id);
        normalizeAndValidate(request);
        ensureCodeUnique(request.getDiseaseCode(), id);
        apply(category, request);
        diseaseCategoryMapper.updateById(category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        diseaseCategoryMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, DiseaseStatusRequest request) {
        DiseaseCategory category = getRequired(id);
        category.setStatus(request.getStatus());
        diseaseCategoryMapper.updateById(category);
    }

    @Override
    public List<DiseaseCategoryVO> listEnabled() {
        return diseaseCategoryMapper.selectList(new LambdaQueryWrapper<DiseaseCategory>()
                        .eq(DiseaseCategory::getStatus, 1)
                        .orderByAsc(DiseaseCategory::getSortOrder)
                        .orderByAsc(DiseaseCategory::getId))
                .stream().map(this::toVO).toList();
    }

    private DiseaseCategory getRequired(Long id) {
        DiseaseCategory category = diseaseCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "病害类别不存在");
        }
        return category;
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        long count = diseaseCategoryMapper.selectCount(new LambdaQueryWrapper<DiseaseCategory>()
                .eq(DiseaseCategory::getDiseaseCode, code)
                .ne(excludeId != null, DiseaseCategory::getId, excludeId));
        if (count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "病害编码已存在");
        }
    }

    private void normalizeAndValidate(DiseaseCategorySaveRequest request) {
        request.setDiseaseCode(normalize(request.getDiseaseCode()));
        request.setDiseaseType(normalize(request.getDiseaseType()));
        request.setSeverityLevel(normalize(request.getSeverityLevel()));
        if (!SeverityLevel.isValid(request.getSeverityLevel())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "严重程度仅支持 LOW、MEDIUM、HIGH、CRITICAL");
        }
    }

    private void normalizeQuery(DiseaseCategoryPageQuery query) {
        if (StringUtils.hasText(query.getDiseaseType())) {
            query.setDiseaseType(normalize(query.getDiseaseType()));
        }
        if (StringUtils.hasText(query.getSeverityLevel())) {
            query.setSeverityLevel(normalize(query.getSeverityLevel()));
            if (!SeverityLevel.isValid(query.getSeverityLevel())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "严重程度参数不正确");
            }
        }
    }

    private void apply(DiseaseCategory category, DiseaseCategorySaveRequest request) {
        category.setDiseaseName(request.getDiseaseName().trim());
        category.setDiseaseCode(request.getDiseaseCode());
        category.setDiseaseType(request.getDiseaseType());
        category.setSymptomDescription(trimToNull(request.getSymptomDescription()));
        category.setPreventionAdvice(trimToNull(request.getPreventionAdvice()));
        category.setSeverityLevel(request.getSeverityLevel());
        category.setStatus(request.getStatus());
        category.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    private DiseaseCategoryVO toVO(DiseaseCategory category) {
        return DiseaseCategoryVO.builder()
                .id(category.getId()).diseaseName(category.getDiseaseName())
                .diseaseCode(category.getDiseaseCode()).diseaseType(category.getDiseaseType())
                .symptomDescription(category.getSymptomDescription()).preventionAdvice(category.getPreventionAdvice())
                .severityLevel(category.getSeverityLevel()).status(category.getStatus())
                .sortOrder(category.getSortOrder()).createTime(category.getCreateTime())
                .updateTime(category.getUpdateTime()).build();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
