package com.lxy.agrivision.farm.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.farm.dto.EnableStatusRequest;
import com.lxy.agrivision.farm.dto.FarmBasePageQuery;
import com.lxy.agrivision.farm.dto.FarmBaseSaveRequest;
import com.lxy.agrivision.farm.vo.FarmBaseVO;

public interface FarmBaseService {

    PageResult<FarmBaseVO> page(FarmBasePageQuery query);

    FarmBaseVO getDetail(Long id);

    Long create(FarmBaseSaveRequest request);

    void update(Long id, FarmBaseSaveRequest request);

    void delete(Long id);

    void updateStatus(Long id, EnableStatusRequest request);
}
