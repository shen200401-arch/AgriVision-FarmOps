package com.lxy.agrivision.farm.service;

import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.entity.FarmBase;
import com.lxy.agrivision.farm.entity.FarmGreenhouse;
import com.lxy.agrivision.farm.entity.FarmPlot;
import com.lxy.agrivision.farm.mapper.FarmBaseMapper;
import com.lxy.agrivision.farm.mapper.FarmGreenhouseMapper;
import com.lxy.agrivision.farm.mapper.FarmPlotMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FarmRelationValidator {

    private final FarmBaseMapper farmBaseMapper;
    private final FarmGreenhouseMapper greenhouseMapper;
    private final FarmPlotMapper plotMapper;

    public FarmBase requireEnabledFarm(Long farmId) {
        FarmBase farm = farmBaseMapper.selectById(farmId);
        if (farm == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所属农场不存在");
        }
        if (!Integer.valueOf(1).equals(farm.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "所属农场已禁用");
        }
        return farm;
    }

    public FarmGreenhouse requireEnabledGreenhouse(Long greenhouseId, Long farmId) {
        FarmGreenhouse greenhouse = greenhouseMapper.selectById(greenhouseId);
        if (greenhouse == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所属温室不存在");
        }
        if (!greenhouse.getFarmId().equals(farmId)) {
            throw new BusinessException(ResultCode.CONFLICT, "温室不属于所选农场");
        }
        if (!Integer.valueOf(1).equals(greenhouse.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "所属温室已禁用");
        }
        return greenhouse;
    }

    public FarmPlot requireEnabledPlot(Long plotId, Long farmId, Long greenhouseId) {
        FarmPlot plot = plotMapper.selectById(plotId);
        if (plot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所属地块不存在");
        }
        if (!plot.getFarmId().equals(farmId) || !plot.getGreenhouseId().equals(greenhouseId)) {
            throw new BusinessException(ResultCode.CONFLICT, "地块与所选农场、温室关系不一致");
        }
        if (!Integer.valueOf(1).equals(plot.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "所属地块已禁用");
        }
        return plot;
    }

    public FarmPlot requireEnabledPlotPath(Long plotId) {
        FarmPlot plot = plotMapper.selectById(plotId);
        if (plot == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所属地块不存在");
        }
        requireEnabledFarm(plot.getFarmId());
        requireEnabledGreenhouse(plot.getGreenhouseId(), plot.getFarmId());
        return requireEnabledPlot(plotId, plot.getFarmId(), plot.getGreenhouseId());
    }
}
