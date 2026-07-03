package com.lxy.agrivision.farm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.PlotPageQuery;
import com.lxy.agrivision.farm.dto.PlotSaveRequest;
import com.lxy.agrivision.farm.entity.CropBatch;
import com.lxy.agrivision.farm.entity.FarmGreenhouse;
import com.lxy.agrivision.farm.entity.FarmPlot;
import com.lxy.agrivision.farm.enums.EnableStatus;
import com.lxy.agrivision.farm.mapper.CropBatchMapper;
import com.lxy.agrivision.farm.mapper.FarmGreenhouseMapper;
import com.lxy.agrivision.farm.mapper.FarmPlotMapper;
import com.lxy.agrivision.farm.service.FarmPlotService;
import com.lxy.agrivision.farm.service.FarmRelationValidator;
import com.lxy.agrivision.farm.vo.PlotVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmPlotServiceImpl implements FarmPlotService {

    private final FarmPlotMapper plotMapper;
    private final FarmGreenhouseMapper greenhouseMapper;
    private final CropBatchMapper cropBatchMapper;
    private final FarmRelationValidator relationValidator;

    @Override
    public PageResult<PlotVO> page(PlotPageQuery query) {
        Page<PlotVO> page = plotMapper.selectPageVO(new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    public PlotVO getDetail(Long id) {
        PlotVO plot = plotMapper.selectVOById(id);
        if (plot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "地块不存在");
        }
        return plot;
    }

    @Override
    @Transactional
    public Long create(PlotSaveRequest request) {
        validateStatus(request.getStatus());
        validateParents(request);
        ensureCodeUnique(request.getPlotCode(), null);
        FarmPlot plot = new FarmPlot();
        apply(plot, request);
        plotMapper.insert(plot);
        return plot.getId();
    }

    @Override
    @Transactional
    public void update(Long id, PlotSaveRequest request) {
        FarmPlot plot = getRequired(id);
        validateStatus(request.getStatus());
        validateParents(request);
        ensureCodeUnique(request.getPlotCode(), id);
        apply(plot, request);
        plotMapper.updateById(plot);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        long children = cropBatchMapper.selectCount(new LambdaQueryWrapper<CropBatch>()
                .eq(CropBatch::getPlotId, id));
        if (children > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "地块下仍有作物批次，不能删除");
        }
        plotMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, EnableStatusRequest request) {
        FarmPlot plot = getRequired(id);
        validateStatus(request.getStatus());
        if (Integer.valueOf(1).equals(request.getStatus())) {
            relationValidator.requireEnabledFarm(plot.getFarmId());
            relationValidator.requireEnabledGreenhouse(plot.getGreenhouseId(), plot.getFarmId());
        }
        plot.setStatus(request.getStatus());
        plotMapper.updateById(plot);
    }

    @Override
    public List<PlotVO> listByGreenhouse(Long greenhouseId) {
        FarmGreenhouse greenhouse = greenhouseMapper.selectById(greenhouseId);
        if (greenhouse == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所属温室不存在");
        }
        relationValidator.requireEnabledFarm(greenhouse.getFarmId());
        relationValidator.requireEnabledGreenhouse(greenhouseId, greenhouse.getFarmId());
        return plotMapper.selectEnabledByGreenhouseId(greenhouseId);
    }

    private void validateParents(PlotSaveRequest request) {
        relationValidator.requireEnabledFarm(request.getFarmId());
        relationValidator.requireEnabledGreenhouse(request.getGreenhouseId(), request.getFarmId());
    }

    private FarmPlot getRequired(Long id) {
        FarmPlot plot = plotMapper.selectById(id);
        if (plot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "地块不存在");
        }
        return plot;
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<FarmPlot> wrapper = new LambdaQueryWrapper<FarmPlot>()
                .eq(FarmPlot::getPlotCode, code.trim())
                .ne(excludeId != null, FarmPlot::getId, excludeId);
        if (plotMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "地块编码已存在");
        }
    }

    private void apply(FarmPlot plot, PlotSaveRequest request) {
        plot.setFarmId(request.getFarmId());
        plot.setGreenhouseId(request.getGreenhouseId());
        plot.setPlotName(request.getPlotName().trim());
        plot.setPlotCode(request.getPlotCode().trim());
        plot.setAreaMu(request.getAreaMu());
        plot.setSoilType(trimToNull(request.getSoilType()));
        plot.setIrrigationType(trimToNull(request.getIrrigationType()));
        plot.setStatus(request.getStatus());
        plot.setDescription(trimToNull(request.getDescription()));
    }

    private void validateStatus(Integer status) {
        if (!EnableStatus.isValid(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "状态只能为 0 或 1");
        }
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
