package com.lxy.agrivision.farm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.FarmBasePageQuery;
import com.lxy.agrivision.farm.dto.FarmBaseSaveRequest;
import com.lxy.agrivision.farm.entity.FarmBase;
import com.lxy.agrivision.farm.entity.FarmGreenhouse;
import com.lxy.agrivision.farm.enums.EnableStatus;
import com.lxy.agrivision.farm.mapper.FarmBaseMapper;
import com.lxy.agrivision.farm.mapper.FarmGreenhouseMapper;
import com.lxy.agrivision.farm.service.FarmBaseService;
import com.lxy.agrivision.farm.vo.FarmBaseVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FarmBaseServiceImpl implements FarmBaseService {

    private final FarmBaseMapper farmBaseMapper;
    private final FarmGreenhouseMapper greenhouseMapper;

    @Override
    public PageResult<FarmBaseVO> page(FarmBasePageQuery query) {
        LambdaQueryWrapper<FarmBase> wrapper = new LambdaQueryWrapper<FarmBase>()
                .and(StringUtils.hasText(query.getKeyword()), item -> item
                        .like(FarmBase::getFarmName, query.getKeyword())
                        .or().like(FarmBase::getFarmCode, query.getKeyword())
                        .or().like(FarmBase::getManagerName, query.getKeyword()))
                .eq(query.getStatus() != null, FarmBase::getStatus, query.getStatus())
                .eq(StringUtils.hasText(query.getProvince()), FarmBase::getProvince, query.getProvince())
                .eq(StringUtils.hasText(query.getCity()), FarmBase::getCity, query.getCity())
                .orderByDesc(FarmBase::getId);
        Page<FarmBase> page = farmBaseMapper.selectPage(new Page<>(query.getPageNum(), query.getPageSize()), wrapper);
        List<FarmBaseVO> records = page.getRecords().stream().map(this::toVO).toList();
        return new PageResult<>(page.getTotal(), page.getPages(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    public FarmBaseVO getDetail(Long id) {
        return toVO(getRequired(id));
    }

    @Override
    @Transactional
    public Long create(FarmBaseSaveRequest request) {
        validateStatus(request.getStatus());
        ensureCodeUnique(request.getFarmCode(), null);
        FarmBase farm = new FarmBase();
        apply(farm, request);
        farmBaseMapper.insert(farm);
        return farm.getId();
    }

    @Override
    @Transactional
    public void update(Long id, FarmBaseSaveRequest request) {
        FarmBase farm = getRequired(id);
        validateStatus(request.getStatus());
        ensureCodeUnique(request.getFarmCode(), id);
        apply(farm, request);
        farmBaseMapper.updateById(farm);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        getRequired(id);
        long children = greenhouseMapper.selectCount(new LambdaQueryWrapper<FarmGreenhouse>()
                .eq(FarmGreenhouse::getFarmId, id));
        if (children > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "农场下仍有温室，不能删除");
        }
        farmBaseMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, EnableStatusRequest request) {
        FarmBase farm = getRequired(id);
        validateStatus(request.getStatus());
        farm.setStatus(request.getStatus());
        farmBaseMapper.updateById(farm);
    }

    private FarmBase getRequired(Long id) {
        FarmBase farm = farmBaseMapper.selectById(id);
        if (farm == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "农场不存在");
        }
        return farm;
    }

    private void ensureCodeUnique(String code, Long excludeId) {
        LambdaQueryWrapper<FarmBase> wrapper = new LambdaQueryWrapper<FarmBase>()
                .eq(FarmBase::getFarmCode, code.trim())
                .ne(excludeId != null, FarmBase::getId, excludeId);
        if (farmBaseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "农场编码已存在");
        }
    }

    private void apply(FarmBase farm, FarmBaseSaveRequest request) {
        farm.setFarmName(request.getFarmName().trim());
        farm.setFarmCode(request.getFarmCode().trim());
        farm.setProvince(trimToNull(request.getProvince()));
        farm.setCity(trimToNull(request.getCity()));
        farm.setDistrict(trimToNull(request.getDistrict()));
        farm.setAddress(trimToNull(request.getAddress()));
        farm.setManagerName(trimToNull(request.getManagerName()));
        farm.setManagerPhone(trimToNull(request.getManagerPhone()));
        farm.setAreaMu(request.getAreaMu());
        farm.setDescription(trimToNull(request.getDescription()));
        farm.setStatus(request.getStatus());
    }

    private FarmBaseVO toVO(FarmBase farm) {
        return FarmBaseVO.builder()
                .id(farm.getId()).farmName(farm.getFarmName()).farmCode(farm.getFarmCode())
                .province(farm.getProvince()).city(farm.getCity()).district(farm.getDistrict())
                .address(farm.getAddress()).managerName(farm.getManagerName())
                .managerPhone(farm.getManagerPhone()).areaMu(farm.getAreaMu())
                .description(farm.getDescription()).status(farm.getStatus())
                .createTime(farm.getCreateTime()).updateTime(farm.getUpdateTime()).build();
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
