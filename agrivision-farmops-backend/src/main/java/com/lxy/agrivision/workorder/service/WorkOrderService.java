package com.lxy.agrivision.workorder.service;

import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.workorder.dto.WorkOrderAssignRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCancelRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCompleteRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderFromDiagnosisRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderPageQuery;
import com.lxy.agrivision.workorder.dto.WorkOrderSaveRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderStartRequest;
import com.lxy.agrivision.workorder.vo.WorkOrderDetailVO;
import com.lxy.agrivision.workorder.vo.WorkOrderOptionsVO;
import com.lxy.agrivision.workorder.vo.WorkOrderSuggestionVO;
import com.lxy.agrivision.workorder.vo.WorkOrderVO;

public interface WorkOrderService {

    PageResult<WorkOrderVO> page(WorkOrderPageQuery query);

    PageResult<WorkOrderVO> myPage(WorkOrderPageQuery query);

    WorkOrderDetailVO getDetail(Long id);

    WorkOrderOptionsVO options();

    WorkOrderSuggestionVO getDiagnosisSuggestion(Long diagnosisRecordId);

    Long create(WorkOrderSaveRequest request);

    Long createFromDiagnosis(Long diagnosisRecordId, WorkOrderFromDiagnosisRequest request);

    void update(Long id, WorkOrderSaveRequest request);

    void delete(Long id);

    void assign(Long id, WorkOrderAssignRequest request);

    void start(Long id, WorkOrderStartRequest request);

    void complete(Long id, WorkOrderCompleteRequest request);

    void cancel(Long id, WorkOrderCancelRequest request);
}
