package com.lxy.agrivision.farm.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.GreenhousePageQuery;
import com.lxy.agrivision.farm.dto.GreenhouseSaveRequest;
import com.lxy.agrivision.farm.vo.GreenhouseVO;

import java.util.List;

public interface FarmGreenhouseService {

    PageResult<GreenhouseVO> page(GreenhousePageQuery query);

    GreenhouseVO getDetail(Long id);

    Long create(GreenhouseSaveRequest request);

    void update(Long id, GreenhouseSaveRequest request);

    void delete(Long id);

    void updateStatus(Long id, EnableStatusRequest request);

    List<GreenhouseVO> listByFarm(Long farmId);
}
