package com.lxy.agrivision.farm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.GreenhousePageQuery;
import com.lxy.agrivision.farm.dto.GreenhouseSaveRequest;
import com.lxy.agrivision.farm.entity.FarmGreenhouse;
import com.lxy.agrivision.farm.entity.FarmPlot;
import com.lxy.agrivision.farm.enums.EnableStatus;
import com.lxy.agrivision.farm.mapper.FarmGreenhouseMapper;
import com.lxy.agrivision.farm.mapper.FarmPlotMapper;
import com.lxy.agrivision.farm.service.FarmGreenhouseService;
import com.lxy.agrivision.farm.service.FarmRelationValidator;
import com.lxy.agrivision.farm.vo.GreenhouseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmGreenhouseServiceImpl implements FarmGreenhouseService {

    private final FarmGreenhouseMapper greenhouseMapper;
    private final FarmPlotMapper plotMapper;
    private final FarmRelationValidator relationValidator;

    @Override
    public PageResult<GreenhouseVO> page(GreenhousePageQuery query) {
        Page<GreenhouseVO> page = greenhouseMapper.selectPageVO(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    public GreenhouseVO getDetail(Long id) {
        GreenhouseVO greenhouse = greenhouseMapper.selectVOById(id);
        if (greenhouse == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "温室不存在");
        }
        return greenhouse;
    }

    @Override
    @Transactional
    public Long create(GreenhouseSaveRequest request) {
        validateStatus(request.getStatus());
        relationValidator.requireEnabledFarm(request.getFarmId());
        ensureCodeUnique(request.getGreenhouseCode(), null);
        FarmGreenhouse greenhouse = new FarmGreenhouse();
        apply(greenhouse, request);
        greenhouseMapper.insert(greenhouse);
        return greenhouse.getId();
    }

    @Override
    @Transactional
    public void update(Long id, GreenhouseSaveRequest request) {
        FarmGreenhouse greenhouse = getRequired(id);
        validateStatus(request.getStatus());
        relationValidator.requireEnabledFarm(request.getFarmId());
        ensureCodeUnique(request.getGreenhouseCode(), id);
        apply(greenhouse, request);
        greenhouseMapper.updateById(greenhouse);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        long children = plotMapper.selectCount(new LambdaQueryWrapper<FarmPlot>()
                .eq(FarmPlot::getGreenhouseId, id));
        if (children > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "温室下仍有地块，不能删除");
        }
        greenhouseMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, EnableStatusRequest request) {
        FarmGreenhouse greenhouse = getRequired(id);
        validateStatus(request.getStatus());
        if (Integer.valueOf(1).equals(request.getStatus())) {
            relationValidator.requireEnabledFarm(greenhouse.getFarmId());
        }
        greenhouse.setStatus(request.getStatus());
        greenhouseMapper.updateById(greenhouse);
    }

    @Override
    public List<GreenhouseVO> listByFarm(Long farmId) {
        relationValidator.requireEnabledFarm(farmId);
        return greenhouseMapper.selectEnabledByFarmId(farmId);
    }

    private FarmGreenhouse getRequired(Long id) {
        FarmGreenhouse greenhouse = greenhouseMapper.selectById(id);
        if (greenhouse == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "温室不存在");
        }
        return greenhouse;
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<FarmGreenhouse> wrapper = new LambdaQueryWrapper<FarmGreenhouse>()
                .eq(FarmGreenhouse::getGreenhouseCode, code.trim())
                .ne(excludeId != null, FarmGreenhouse::getId, excludeId);
        if (greenhouseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "温室编码已存在");
        }
    }

    private void apply(FarmGreenhouse greenhouse, GreenhouseSaveRequest request) {
        greenhouse.setFarmId(request.getFarmId());
        greenhouse.setGreenhouseName(request.getGreenhouseName().trim());
        greenhouse.setGreenhouseCode(request.getGreenhouseCode().trim());
        greenhouse.setGreenhouseType(trimToNull(request.getGreenhouseType()));
        greenhouse.setAreaMu(request.getAreaMu());
        greenhouse.setManagerName(trimToNull(request.getManagerName()));
        greenhouse.setStatus(request.getStatus());
        greenhouse.setDescription(trimToNull(request.getDescription()));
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
