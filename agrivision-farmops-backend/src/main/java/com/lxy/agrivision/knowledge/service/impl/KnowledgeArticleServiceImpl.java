package com.lxy.agrivision.knowledge.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.entity.DiseaseCategory;
import com.lxy.agrivision.diagnosis.enums.SeverityLevel;
import com.lxy.agrivision.diagnosis.mapper.DiseaseCategoryMapper;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePageQuery;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticlePublishStatusRequest;
import com.lxy.agrivision.knowledge.dto.KnowledgeArticleSaveRequest;
import com.lxy.agrivision.knowledge.entity.KnowledgeArticle;
import com.lxy.agrivision.knowledge.enums.ApplicableGrowthStage;
import com.lxy.agrivision.knowledge.enums.ArticlePublishStatus;
import com.lxy.agrivision.knowledge.enums.ArticleSourceType;
import com.lxy.agrivision.knowledge.mapper.KnowledgeArticleMapper;
import com.lxy.agrivision.knowledge.service.KnowledgeArticleService;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleOptionsVO;
import com.lxy.agrivision.knowledge.vo.KnowledgeArticleVO;
import com.lxy.agrivision.knowledge.vo.KnowledgeOptionVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class KnowledgeArticleServiceImpl implements KnowledgeArticleService {

    private final KnowledgeArticleMapper knowledgeArticleMapper;
    private final DiseaseCategoryMapper diseaseCategoryMapper;

    @Override
    public PageResult<KnowledgeArticleVO> page(KnowledgeArticlePageQuery query) {
        normalizeQuery(query);
        Page<KnowledgeArticleVO> page = knowledgeArticleMapper.selectPageVO(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    @Transactional
    public KnowledgeArticleVO getDetail(Long id) {
        KnowledgeArticleVO detail = knowledgeArticleMapper.selectDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "知识库文章不存在");
        }
        knowledgeArticleMapper.increaseViewCount(id);
        detail.setViewCount(detail.getViewCount() == null ? 1L : detail.getViewCount() + 1);
        return detail;
    }

    @Override
    @Transactional
    public Long create(KnowledgeArticleSaveRequest request) {
        normalizeAndValidate(request);
        ensureArticleCodeUnique(request.getArticleCode(), null);
        ensureDiseaseExists(request.getDiseaseId());
        KnowledgeArticle article = new KnowledgeArticle();
        apply(article, request);
        article.setViewCount(0L);
        knowledgeArticleMapper.insert(article);
        return article.getId();
    }

    @Override
    @Transactional
    public void update(Long id, KnowledgeArticleSaveRequest request) {
        KnowledgeArticle article = getRequired(id);
        normalizeAndValidate(request);
        ensureArticleCodeUnique(request.getArticleCode(), id);
        ensureDiseaseExists(request.getDiseaseId());
        apply(article, request);
        knowledgeArticleMapper.updateById(article);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        knowledgeArticleMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updatePublishStatus(Long id, KnowledgeArticlePublishStatusRequest request) {
        KnowledgeArticle article = getRequired(id);
        String publishStatus = normalize(request.getPublishStatus());
        if (!ArticlePublishStatus.isValid(publishStatus)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "发布状态不正确");
        }
        article.setPublishStatus(publishStatus);
        knowledgeArticleMapper.updateById(article);
    }

    @Override
    public KnowledgeArticleOptionsVO options() {
        KnowledgeArticleOptionsVO options = new KnowledgeArticleOptionsVO();
        options.setSourceTypes(toOptions(ArticleSourceType.values()));
        options.setPublishStatuses(toOptions(ArticlePublishStatus.values()));
        options.setGrowthStages(toOptions(ApplicableGrowthStage.values()));
        options.setSeverityLevels(Arrays.stream(SeverityLevel.values())
                .map(item -> new KnowledgeOptionVO(item.getDescription(), item.getCode()))
                .toList());
        return options;
    }

    private KnowledgeArticle getRequired(Long id) {
        KnowledgeArticle article = knowledgeArticleMapper.selectById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "知识库文章不存在");
        }
        return article;
    }

    private void ensureDiseaseExists(Long diseaseId) {
        DiseaseCategory disease = diseaseCategoryMapper.selectById(diseaseId);
        if (disease == null || disease.getStatus() == null || disease.getStatus() != 1) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "请选择启用状态的病害类别");
        }
    }

    private void ensureArticleCodeUnique(String articleCode, Long excludeId) {
        long count = knowledgeArticleMapper.selectCount(new LambdaQueryWrapper<KnowledgeArticle>()
                .eq(KnowledgeArticle::getArticleCode, articleCode)
                .ne(excludeId != null, KnowledgeArticle::getId, excludeId));
        if (count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "文章编码已存在");
        }
    }

    private void normalizeQuery(KnowledgeArticlePageQuery query) {
        query.setCropName(trimToNull(query.getCropName()));
        query.setApplicableStage(normalizeNullable(query.getApplicableStage()));
        query.setSeverityLevel(normalizeNullable(query.getSeverityLevel()));
        query.setSourceType(normalizeNullable(query.getSourceType()));
        query.setPublishStatus(normalizeNullable(query.getPublishStatus()));
        validateEnums(query.getApplicableStage(), query.getSeverityLevel(), query.getSourceType(), query.getPublishStatus());
    }

    private void normalizeAndValidate(KnowledgeArticleSaveRequest request) {
        request.setArticleCode(normalize(request.getArticleCode()));
        request.setCropName(request.getCropName().trim());
        request.setApplicableStage(normalize(request.getApplicableStage()));
        request.setSeverityLevel(normalize(request.getSeverityLevel()));
        request.setSourceType(normalize(request.getSourceType()));
        request.setPublishStatus(normalize(request.getPublishStatus()));
        validateEnums(request.getApplicableStage(), request.getSeverityLevel(), request.getSourceType(), request.getPublishStatus());
    }

    private void validateEnums(String growthStage, String severityLevel, String sourceType, String publishStatus) {
        if (StringUtils.hasText(growthStage) && !ApplicableGrowthStage.isValid(growthStage)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "适用生育阶段不正确");
        }
        if (StringUtils.hasText(severityLevel) && !SeverityLevel.isValid(severityLevel)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "严重程度不正确");
        }
        if (StringUtils.hasText(sourceType) && !ArticleSourceType.isValid(sourceType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "资料来源类型不正确");
        }
        if (StringUtils.hasText(publishStatus) && !ArticlePublishStatus.isValid(publishStatus)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "发布状态不正确");
        }
    }

    private void apply(KnowledgeArticle article, KnowledgeArticleSaveRequest request) {
        article.setArticleCode(request.getArticleCode());
        article.setTitle(request.getTitle().trim());
        article.setDiseaseId(request.getDiseaseId());
        article.setCropName(request.getCropName());
        article.setApplicableStage(request.getApplicableStage());
        article.setSeverityLevel(request.getSeverityLevel());
        article.setSourceType(request.getSourceType());
        article.setPublishStatus(request.getPublishStatus());
        article.setSummary(request.getSummary().trim());
        article.setSymptomKeywords(trimToNull(request.getSymptomKeywords()));
        article.setCauseAnalysis(trimToNull(request.getCauseAnalysis()));
        article.setPreventionMeasures(request.getPreventionMeasures().trim());
        article.setTreatmentPlan(request.getTreatmentPlan().trim());
        article.setMedicationAdvice(trimToNull(request.getMedicationAdvice()));
        article.setFarmingAdvice(trimToNull(request.getFarmingAdvice()));
        article.setReferenceSource(trimToNull(request.getReferenceSource()));
        article.setSourceUrl(trimToNull(request.getSourceUrl()));
        article.setAuthorName(trimToNull(request.getAuthorName()));
        article.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
    }

    private List<KnowledgeOptionVO> toOptions(ArticleSourceType[] values) {
        return Arrays.stream(values).map(item -> new KnowledgeOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<KnowledgeOptionVO> toOptions(ArticlePublishStatus[] values) {
        return Arrays.stream(values).map(item -> new KnowledgeOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<KnowledgeOptionVO> toOptions(ApplicableGrowthStage[] values) {
        return Arrays.stream(values).map(item -> new KnowledgeOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizeNullable(String value) {
        return StringUtils.hasText(value) ? normalize(value) : null;
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
