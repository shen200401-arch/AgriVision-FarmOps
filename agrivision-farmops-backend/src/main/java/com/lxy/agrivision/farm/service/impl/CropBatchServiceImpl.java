package com.lxy.agrivision.farm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.dto.CropBatchPageQuery;
import com.lxy.agrivision.farm.dto.CropBatchSaveRequest;
import com.lxy.agrivision.farm.dto.CropBatchStatusRequest;
import com.lxy.agrivision.farm.entity.CropBatch;
import com.lxy.agrivision.farm.enums.CropBatchStatus;
import com.lxy.agrivision.farm.enums.CropGrowthStage;
import com.lxy.agrivision.farm.mapper.CropBatchMapper;
import com.lxy.agrivision.farm.service.CropBatchService;
import com.lxy.agrivision.farm.service.FarmRelationValidator;
import com.lxy.agrivision.farm.vo.CropBatchVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CropBatchServiceImpl implements CropBatchService {

    private final CropBatchMapper cropBatchMapper;
    private final FarmRelationValidator relationValidator;

    @Override
    public PageResult<CropBatchVO> page(CropBatchPageQuery query) {
        normalizeQuery(query);
        Page<CropBatchVO> page = cropBatchMapper.selectPageVO(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    public CropBatchVO getDetail(Long id) {
        CropBatchVO batch = cropBatchMapper.selectVOById(id);
        if (batch == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "作物批次不存在");
        }
        return batch;
    }

    @Override
    @Transactional
    public Long create(CropBatchSaveRequest request) {
        normalizeAndValidate(request);
        ensureCodeUnique(request.getBatchCode(), null);
        CropBatch batch = new CropBatch();
        apply(batch, request);
        cropBatchMapper.insert(batch);
        return batch.getId();
    }

    @Override
    @Transactional
    public void update(Long id, CropBatchSaveRequest request) {
        CropBatch batch = getRequired(id);
        normalizeAndValidate(request);
        ensureCodeUnique(request.getBatchCode(), id);
        apply(batch, request);
        cropBatchMapper.updateById(batch);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        cropBatchMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, CropBatchStatusRequest request) {
        CropBatch batch = getRequired(id);
        String status = normalize(request.getStatus());
        validateBatchStatus(status);
        relationValidator.requireEnabledFarm(batch.getFarmId());
        relationValidator.requireEnabledGreenhouse(batch.getGreenhouseId(), batch.getFarmId());
        relationValidator.requireEnabledPlot(batch.getPlotId(), batch.getFarmId(), batch.getGreenhouseId());
        batch.setStatus(status);
        cropBatchMapper.updateById(batch);
    }

    @Override
    public List<CropBatchVO> listByPlot(Long plotId) {
        relationValidator.requireEnabledPlotPath(plotId);
        return cropBatchMapper.selectByPlotId(plotId);
    }

    private CropBatch getRequired(Long id) {
        CropBatch batch = cropBatchMapper.selectById(id);
        if (batch == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "作物批次不存在");
        }
        return batch;
    }

    private void normalizeAndValidate(CropBatchSaveRequest request) {
        request.setGrowthStage(normalize(request.getGrowthStage()));
        request.setStatus(normalize(request.getStatus()));
        validateGrowthStage(request.getGrowthStage());
        validateBatchStatus(request.getStatus());
        if (request.getExpectedHarvestDate().isBefore(request.getPlantingDate())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "预计采收日期不能早于种植日期");
        }
        relationValidator.requireEnabledFarm(request.getFarmId());
        relationValidator.requireEnabledGreenhouse(request.getGreenhouseId(), request.getFarmId());
        relationValidator.requireEnabledPlot(request.getPlotId(), request.getFarmId(), request.getGreenhouseId());
    }

    private void normalizeQuery(CropBatchPageQuery query) {
        if (StringUtils.hasText(query.getGrowthStage())) {
            query.setGrowthStage(normalize(query.getGrowthStage()));
            validateGrowthStage(query.getGrowthStage());
        }
        if (StringUtils.hasText(query.getStatus())) {
            query.setStatus(normalize(query.getStatus()));
            validateBatchStatus(query.getStatus());
        }
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<CropBatch> wrapper = new LambdaQueryWrapper<CropBatch>()
                .eq(CropBatch::getBatchCode, code.trim())
                .ne(excludeId != null, CropBatch::getId, excludeId);
        if (cropBatchMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "作物批次编码已存在");
        }
    }

    private void apply(CropBatch batch, CropBatchSaveRequest request) {
        batch.setFarmId(request.getFarmId());
        batch.setGreenhouseId(request.getGreenhouseId());
        batch.setPlotId(request.getPlotId());
        batch.setCropName(request.getCropName().trim());
        batch.setVariety(request.getVariety().trim());
        batch.setBatchCode(request.getBatchCode().trim());
        batch.setPlantingDate(request.getPlantingDate());
        batch.setExpectedHarvestDate(request.getExpectedHarvestDate());
        batch.setGrowthStage(request.getGrowthStage());
        batch.setStatus(request.getStatus());
        batch.setDescription(trimToNull(request.getDescription()));
    }

    private void validateBatchStatus(String status) {
        if (!CropBatchStatus.isValid(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "批次状态仅支持 PLANNED、GROWING、HARVESTED、TERMINATED");
        }
    }

    private void validateGrowthStage(String growthStage) {
        if (!CropGrowthStage.isValid(growthStage)) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "生育阶段仅支持 SEEDLING、VEGETATIVE、FLOWERING、FRUITING、RIPENING、HARVESTED");
        }
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
