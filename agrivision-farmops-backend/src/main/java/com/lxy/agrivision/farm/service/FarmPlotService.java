package com.lxy.agrivision.farm.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.PlotPageQuery;
import com.lxy.agrivision.farm.dto.PlotSaveRequest;
import com.lxy.agrivision.farm.vo.PlotVO;

import java.util.List;

public interface FarmPlotService {

    PageResult<PlotVO> page(PlotPageQuery query);

    PlotVO getDetail(Long id);

    Long create(PlotSaveRequest request);

    void update(Long id, PlotSaveRequest request);

    void delete(Long id);

    void updateStatus(Long id, EnableStatusRequest request);

    List<PlotVO> listByGreenhouse(Long greenhouseId);
}
