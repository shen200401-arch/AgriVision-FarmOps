package com.lxy.agrivision.farm.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.farm.dto.CropBatchPageQuery;
import com.lxy.agrivision.farm.dto.CropBatchSaveRequest;
import com.lxy.agrivision.farm.dto.CropBatchStatusRequest;
import com.lxy.agrivision.farm.vo.CropBatchVO;

import java.util.List;

public interface CropBatchService {

    PageResult<CropBatchVO> page(CropBatchPageQuery query);

    CropBatchVO getDetail(Long id);

    Long create(CropBatchSaveRequest request);

    void update(Long id, CropBatchSaveRequest request);

    void delete(Long id);

    void updateStatus(Long id, CropBatchStatusRequest request);

    List<CropBatchVO> listByPlot(Long plotId);
}
