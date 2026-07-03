package com.lxy.agrivision.diagnosis.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategoryPageQuery;
import com.lxy.agrivision.diagnosis.dto.DiseaseCategorySaveRequest;
import com.lxy.agrivision.diagnosis.dto.DiseaseStatusRequest;
import com.lxy.agrivision.diagnosis.vo.DiseaseCategoryVO;

import java.util.List;

public interface DiseaseCategoryService {

    PageResult<DiseaseCategoryVO> page(DiseaseCategoryPageQuery query);

    DiseaseCategoryVO getDetail(Long id);

    Long create(DiseaseCategorySaveRequest request);

    void update(Long id, DiseaseCategorySaveRequest request);

    void delete(Long id);

    void updateStatus(Long id, DiseaseStatusRequest request);

    List<DiseaseCategoryVO> listEnabled();
}
