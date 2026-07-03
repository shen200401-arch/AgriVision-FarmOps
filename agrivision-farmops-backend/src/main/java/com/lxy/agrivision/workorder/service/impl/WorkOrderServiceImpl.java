package com.lxy.agrivision.workorder.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lxy.agrivision.auth.utils.SecurityUtils;
import com.lxy.agrivision.common.api.PageResult;
import com.lxy.agrivision.common.api.ResultCode;
import com.lxy.agrivision.diagnosis.entity.DiagnosisRecord;
import com.lxy.agrivision.diagnosis.enums.DiagnosisStatus;
import com.lxy.agrivision.diagnosis.mapper.DiagnosisRecordMapper;
import com.lxy.agrivision.diagnosis.vo.DiagnosisDetailVO;
import com.lxy.agrivision.exception.BusinessException;
import com.lxy.agrivision.farm.entity.CropBatch;
import com.lxy.agrivision.farm.mapper.CropBatchMapper;
import com.lxy.agrivision.farm.service.FarmRelationValidator;
import com.lxy.agrivision.system.entity.SysUser;
import com.lxy.agrivision.system.mapper.SysUserMapper;
import com.lxy.agrivision.workorder.dto.WorkOrderAssignRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCancelRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderCompleteRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderFromDiagnosisRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderPageQuery;
import com.lxy.agrivision.workorder.dto.WorkOrderSaveRequest;
import com.lxy.agrivision.workorder.dto.WorkOrderStartRequest;
import com.lxy.agrivision.workorder.entity.WorkOrder;
import com.lxy.agrivision.workorder.entity.WorkOrderProcess;
import com.lxy.agrivision.workorder.enums.WorkOrderPriority;
import com.lxy.agrivision.workorder.enums.WorkOrderProcessAction;
import com.lxy.agrivision.workorder.enums.WorkOrderSourceType;
import com.lxy.agrivision.workorder.enums.WorkOrderStatus;
import com.lxy.agrivision.workorder.enums.WorkOrderType;
import com.lxy.agrivision.workorder.mapper.WorkOrderMapper;
import com.lxy.agrivision.workorder.mapper.WorkOrderProcessMapper;
import com.lxy.agrivision.workorder.service.WorkOrderService;
import com.lxy.agrivision.workorder.vo.WorkOrderDetailVO;
import com.lxy.agrivision.workorder.vo.WorkOrderOptionVO;
import com.lxy.agrivision.workorder.vo.WorkOrderOptionsVO;
import com.lxy.agrivision.workorder.vo.WorkOrderSuggestionVO;
import com.lxy.agrivision.workorder.vo.WorkOrderVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {

    private static final DateTimeFormatter ORDER_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final WorkOrderMapper workOrderMapper;
    private final WorkOrderProcessMapper processMapper;
    private final DiagnosisRecordMapper diagnosisRecordMapper;
    private final CropBatchMapper cropBatchMapper;
    private final SysUserMapper sysUserMapper;
    private final FarmRelationValidator relationValidator;

    @Override
    public PageResult<WorkOrderVO> page(WorkOrderPageQuery query) {
        normalizeAndValidateQuery(query);
        Page<WorkOrderVO> page = workOrderMapper.selectPageVO(
                new Page<>(query.getPageNum(), query.getPageSize()), query);
        return PageResult.from(page);
    }

    @Override
    public PageResult<WorkOrderVO> myPage(WorkOrderPageQuery query) {
        query.setAssigneeId(SecurityUtils.getCurrentUserId());
        return page(query);
    }

    @Override
    public WorkOrderDetailVO getDetail(Long id) {
        WorkOrderDetailVO detail = workOrderMapper.selectDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "农事工单不存在");
        }
        detail.setProcesses(processMapper.selectByWorkOrderId(id));
        return detail;
    }

    @Override
    public WorkOrderOptionsVO options() {
        WorkOrderOptionsVO options = new WorkOrderOptionsVO();
        options.setSourceTypes(toOptions(WorkOrderSourceType.values()));
        options.setWorkTypes(toOptions(WorkOrderType.values()));
        options.setPriorities(toOptions(WorkOrderPriority.values()));
        options.setStatuses(toOptions(WorkOrderStatus.values()));
        options.setProcessActions(toOptions(WorkOrderProcessAction.values()));
        return options;
    }

    @Override
    public WorkOrderSuggestionVO getDiagnosisSuggestion(Long diagnosisRecordId) {
        DiagnosisRecord diagnosis = requireDiagnosisRecord(diagnosisRecordId);
        DiagnosisDetailVO detail = diagnosisRecordMapper.selectDetailById(diagnosisRecordId);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断记录生产区域信息不完整，无法生成工单建议");
        }
        return buildDiagnosisSuggestion(diagnosis, detail);
    }

    @Override
    @Transactional
    public Long create(WorkOrderSaveRequest request) {
        NormalizedOrder normalized = normalizeAndValidateSaveRequest(request);
        WorkOrder order = new WorkOrder();
        order.setOrderNo(generateOrderNo());
        order.setCreatorId(SecurityUtils.getCurrentUserId());
        order.setStatus(WorkOrderStatus.PENDING.name());
        apply(order, request, normalized);
        workOrderMapper.insert(order);
        addProcess(order.getId(), WorkOrderProcessAction.CREATED, null, order.getStatus(), "创建农事工单");
        if (order.getAssigneeId() != null) {
            addProcess(order.getId(), WorkOrderProcessAction.ASSIGNED, order.getStatus(), order.getStatus(),
                    "创建时分派给用户 ID：" + order.getAssigneeId());
        }
        return order.getId();
    }

    @Override
    @Transactional
    public Long createFromDiagnosis(Long diagnosisRecordId, WorkOrderFromDiagnosisRequest request) {
        WorkOrderFromDiagnosisRequest payload = request == null ? new WorkOrderFromDiagnosisRequest() : request;
        ensureNoActiveDiagnosisWorkOrder(diagnosisRecordId);
        WorkOrderSuggestionVO suggestion = getDiagnosisSuggestion(diagnosisRecordId);

        WorkOrderSaveRequest saveRequest = new WorkOrderSaveRequest();
        saveRequest.setTitle(firstText(payload.getTitle(), suggestion.getTitle()));
        saveRequest.setSourceType(WorkOrderSourceType.DIAGNOSIS.name());
        saveRequest.setDiagnosisRecordId(diagnosisRecordId);
        saveRequest.setAssigneeId(payload.getAssigneeId());
        saveRequest.setWorkType(firstText(payload.getWorkType(), suggestion.getWorkType()));
        saveRequest.setPriority(firstText(payload.getPriority(), suggestion.getPriority()));
        saveRequest.setDueTime(payload.getDueTime() == null ? suggestion.getDueTime() : payload.getDueTime());
        saveRequest.setDescription(firstText(payload.getDescription(), suggestion.getDescription()));
        return create(saveRequest);
    }

    @Override
    @Transactional
    public void update(Long id, WorkOrderSaveRequest request) {
        WorkOrder order = getRequired(id);
        ensureCanModify(order);
        NormalizedOrder normalized = normalizeAndValidateSaveRequest(request);
        apply(order, request, normalized);
        order.setResult(null);
        order.setCancelReason(null);
        workOrderMapper.updateById(order);
        addProcess(id, WorkOrderProcessAction.UPDATED, order.getStatus(), order.getStatus(), "修改农事工单");
    }

    @Override
    @Transactional
    public void delete(Long id) {
        WorkOrder order = getRequired(id);
        if (WorkOrderStatus.PROCESSING.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "处理中工单不能直接删除，请先完成或取消");
        }
        processMapper.delete(new LambdaQueryWrapper<WorkOrderProcess>().eq(WorkOrderProcess::getWorkOrderId, id));
        workOrderMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void assign(Long id, WorkOrderAssignRequest request) {
        WorkOrder order = getRequired(id);
        ensureCanModify(order);
        requireEnabledUser(request.getAssigneeId(), "负责人不存在或已禁用");
        order.setAssigneeId(request.getAssigneeId());
        workOrderMapper.updateById(order);
        String content = StringUtils.hasText(request.getComment())
                ? request.getComment().trim()
                : "分派工单给用户 ID：" + request.getAssigneeId();
        addProcess(id, WorkOrderProcessAction.ASSIGNED, order.getStatus(), order.getStatus(), content);
    }

    @Override
    @Transactional
    public void start(Long id, WorkOrderStartRequest request) {
        WorkOrder order = getRequired(id);
        if (!WorkOrderStatus.PENDING.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "只有待处理工单可以开始处理");
        }
        String fromStatus = order.getStatus();
        order.setStatus(WorkOrderStatus.PROCESSING.name());
        workOrderMapper.updateById(order);
        String content = request != null && StringUtils.hasText(request.getComment())
                ? request.getComment().trim()
                : "开始处理农事工单";
        addProcess(id, WorkOrderProcessAction.STARTED, fromStatus, order.getStatus(), content);
    }

    @Override
    @Transactional
    public void complete(Long id, WorkOrderCompleteRequest request) {
        WorkOrder order = getRequired(id);
        if (!WorkOrderStatus.PROCESSING.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "只有处理中工单可以完成");
        }
        String fromStatus = order.getStatus();
        order.setStatus(WorkOrderStatus.COMPLETED.name());
        order.setCompletedTime(LocalDateTime.now());
        order.setResult(request.getResult().trim());
        workOrderMapper.updateById(order);
        String content = StringUtils.hasText(request.getComment())
                ? request.getComment().trim()
                : request.getResult().trim();
        addProcess(id, WorkOrderProcessAction.COMPLETED, fromStatus, order.getStatus(), content);
    }

    @Override
    @Transactional
    public void cancel(Long id, WorkOrderCancelRequest request) {
        WorkOrder order = getRequired(id);
        if (WorkOrderStatus.COMPLETED.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "已完成工单不能取消");
        }
        if (WorkOrderStatus.CANCELLED.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "工单已取消");
        }
        String fromStatus = order.getStatus();
        order.setStatus(WorkOrderStatus.CANCELLED.name());
        order.setCancelReason(request.getReason().trim());
        workOrderMapper.updateById(order);
        addProcess(id, WorkOrderProcessAction.CANCELLED, fromStatus, order.getStatus(), request.getReason().trim());
    }

    private WorkOrder getRequired(Long id) {
        WorkOrder order = workOrderMapper.selectById(id);
        if (order == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "农事工单不存在");
        }
        return order;
    }

    private void ensureCanModify(WorkOrder order) {
        if (WorkOrderStatus.COMPLETED.name().equals(order.getStatus())
                || WorkOrderStatus.CANCELLED.name().equals(order.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "已结束工单不能修改");
        }
    }

    private NormalizedOrder normalizeAndValidateSaveRequest(WorkOrderSaveRequest request) {
        if (!StringUtils.hasText(request.getTitle())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "工单标题不能为空");
        }
        if (!StringUtils.hasText(request.getDescription())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "任务说明不能为空");
        }
        String sourceType = normalize(request.getSourceType());
        if (!StringUtils.hasText(sourceType)) {
            sourceType = request.getDiagnosisRecordId() == null
                    ? WorkOrderSourceType.MANUAL.name() : WorkOrderSourceType.DIAGNOSIS.name();
        }
        if (!WorkOrderSourceType.isValid(sourceType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "工单来源仅支持 MANUAL、DIAGNOSIS");
        }
        String workType = normalize(request.getWorkType());
        if (!WorkOrderType.isValid(workType)) {
            throw new BusinessException(ResultCode.BAD_REQUEST,
                    "工单类型仅支持 DISEASE_CONTROL、IRRIGATION、FERTILIZATION、PRUNING、HARVEST、INSPECTION、OTHER");
        }
        String priority = normalize(request.getPriority());
        if (!WorkOrderPriority.isValid(priority)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "优先级仅支持 LOW、MEDIUM、HIGH、URGENT");
        }

        Long farmId = request.getFarmId();
        Long greenhouseId = request.getGreenhouseId();
        Long plotId = request.getPlotId();
        Long cropBatchId = request.getCropBatchId();
        Long diagnosisRecordId = request.getDiagnosisRecordId();

        if (WorkOrderSourceType.DIAGNOSIS.name().equals(sourceType)) {
            DiagnosisRecord diagnosis = requireDiagnosisRecord(diagnosisRecordId);
            ensureSameIfPresent(farmId, diagnosis.getFarmId(), "农场与诊断记录不一致");
            ensureSameIfPresent(greenhouseId, diagnosis.getGreenhouseId(), "温室与诊断记录不一致");
            ensureSameIfPresent(plotId, diagnosis.getPlotId(), "地块与诊断记录不一致");
            ensureSameIfPresent(cropBatchId, diagnosis.getCropBatchId(), "作物批次与诊断记录不一致");
            farmId = diagnosis.getFarmId();
            greenhouseId = diagnosis.getGreenhouseId();
            plotId = diagnosis.getPlotId();
            cropBatchId = cropBatchId == null ? diagnosis.getCropBatchId() : cropBatchId;
        } else {
            if (farmId == null || greenhouseId == null || plotId == null) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "手工工单必须选择农场、温室和地块");
            }
        }

        relationValidator.requireEnabledFarm(farmId);
        relationValidator.requireEnabledGreenhouse(greenhouseId, farmId);
        relationValidator.requireEnabledPlot(plotId, farmId, greenhouseId);
        validateCropBatch(cropBatchId, farmId, greenhouseId, plotId);
        if (request.getAssigneeId() != null) {
            requireEnabledUser(request.getAssigneeId(), "负责人不存在或已禁用");
        }
        return new NormalizedOrder(sourceType, workType, priority, farmId, greenhouseId, plotId, cropBatchId, diagnosisRecordId);
    }

    private DiagnosisRecord requireDiagnosisRecord(Long diagnosisRecordId) {
        if (diagnosisRecordId == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "诊断来源工单必须关联诊断记录");
        }
        DiagnosisRecord diagnosis = diagnosisRecordMapper.selectById(diagnosisRecordId);
        if (diagnosis == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "诊断记录不存在");
        }
        if (DiagnosisStatus.REVIEW_REJECTED.getCode().equals(diagnosis.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT, "审核驳回的诊断记录不能生成工单");
        }
        return diagnosis;
    }

    private void validateCropBatch(Long cropBatchId, Long farmId, Long greenhouseId, Long plotId) {
        if (cropBatchId == null) {
            return;
        }
        CropBatch batch = cropBatchMapper.selectById(cropBatchId);
        if (batch == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "作物批次不存在");
        }
        if (!batch.getFarmId().equals(farmId)
                || !batch.getGreenhouseId().equals(greenhouseId)
                || !batch.getPlotId().equals(plotId)) {
            throw new BusinessException(ResultCode.CONFLICT, "作物批次与所选农场、温室、地块关系不一致");
        }
    }

    private void requireEnabledUser(Long userId, String message) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null || !Integer.valueOf(1).equals(user.getStatus())) {
            throw new BusinessException(ResultCode.NOT_FOUND, message);
        }
    }

    private void apply(WorkOrder order, WorkOrderSaveRequest request, NormalizedOrder normalized) {
        order.setTitle(request.getTitle().trim());
        order.setSourceType(normalized.sourceType());
        order.setDiagnosisRecordId(normalized.diagnosisRecordId());
        order.setFarmId(normalized.farmId());
        order.setGreenhouseId(normalized.greenhouseId());
        order.setPlotId(normalized.plotId());
        order.setCropBatchId(normalized.cropBatchId());
        order.setAssigneeId(request.getAssigneeId());
        order.setWorkType(normalized.workType());
        order.setPriority(normalized.priority());
        order.setDueTime(request.getDueTime());
        order.setDescription(request.getDescription().trim());
    }

    private void addProcess(Long orderId, WorkOrderProcessAction action,
                            String fromStatus, String toStatus, String content) {
        WorkOrderProcess process = new WorkOrderProcess();
        process.setWorkOrderId(orderId);
        process.setOperatorId(SecurityUtils.getCurrentUserId());
        process.setActionType(action.name());
        process.setFromStatus(fromStatus);
        process.setToStatus(toStatus);
        process.setProcessContent(content);
        processMapper.insert(process);
    }

    private void normalizeAndValidateQuery(WorkOrderPageQuery query) {
        if (StringUtils.hasText(query.getSourceType())) {
            query.setSourceType(normalize(query.getSourceType()));
            if (!WorkOrderSourceType.isValid(query.getSourceType())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "工单来源参数不正确");
            }
        }
        if (StringUtils.hasText(query.getWorkType())) {
            query.setWorkType(normalize(query.getWorkType()));
            if (!WorkOrderType.isValid(query.getWorkType())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "工单类型参数不正确");
            }
        }
        if (StringUtils.hasText(query.getPriority())) {
            query.setPriority(normalize(query.getPriority()));
            if (!WorkOrderPriority.isValid(query.getPriority())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "优先级参数不正确");
            }
        }
        if (StringUtils.hasText(query.getStatus())) {
            query.setStatus(normalize(query.getStatus()));
            if (!WorkOrderStatus.isValid(query.getStatus())) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "工单状态参数不正确");
            }
        }
        if (query.getStartTime() != null && query.getEndTime() != null
                && query.getEndTime().isBefore(query.getStartTime())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "结束时间不能早于开始时间");
        }
    }

    private void ensureSameIfPresent(Long actual, Long expected, String message) {
        if (actual != null && !actual.equals(expected)) {
            throw new BusinessException(ResultCode.CONFLICT, message);
        }
    }

    private void ensureNoActiveDiagnosisWorkOrder(Long diagnosisRecordId) {
        long count = workOrderMapper.selectCount(new LambdaQueryWrapper<WorkOrder>()
                .eq(WorkOrder::getDiagnosisRecordId, diagnosisRecordId)
                .in(WorkOrder::getStatus, List.of(
                        WorkOrderStatus.PENDING.name(),
                        WorkOrderStatus.PROCESSING.name())));
        if (count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该诊断记录已存在待处理或处理中工单");
        }
    }

    private WorkOrderSuggestionVO buildDiagnosisSuggestion(DiagnosisRecord diagnosis, DiagnosisDetailVO detail) {
        String diseaseName = firstText(detail.getFinalDiseaseName(), detail.getAiDiseaseName(), "未识别病害");
        String severity = firstText(detail.getFinalSeverity(), detail.getAiSeverity(), "MEDIUM");
        String suggestion = firstText(detail.getFinalSuggestion(), detail.getAiSuggestion(),
                "请结合田间巡检情况确认发病范围，优先处理病叶和高风险植株。");
        boolean healthy = isHealthyDiagnosis(diseaseName);
        String workType = healthy ? WorkOrderType.INSPECTION.name() : WorkOrderType.DISEASE_CONTROL.name();
        String priority = healthy ? WorkOrderPriority.LOW.name() : priorityBySeverity(severity);

        WorkOrderSuggestionVO vo = new WorkOrderSuggestionVO();
        vo.setDiagnosisRecordId(diagnosis.getId());
        vo.setDiagnosisRecordNo(detail.getRecordNo());
        vo.setFarmId(detail.getFarmId());
        vo.setFarmName(detail.getFarmName());
        vo.setGreenhouseId(detail.getGreenhouseId());
        vo.setGreenhouseName(detail.getGreenhouseName());
        vo.setPlotId(detail.getPlotId());
        vo.setPlotName(detail.getPlotName());
        vo.setCropBatchId(detail.getCropBatchId());
        vo.setBatchCode(detail.getBatchCode());
        vo.setDiseaseName(diseaseName);
        vo.setSeverity(severity);
        vo.setSourceType(WorkOrderSourceType.DIAGNOSIS.name());
        vo.setWorkType(workType);
        vo.setPriority(priority);
        vo.setDueTime(defaultDueTime(priority));
        vo.setTitle(defaultDiagnosisOrderTitle(diseaseName, detail.getPlotName(), healthy));
        vo.setDescription(defaultDiagnosisOrderDescription(detail, diseaseName, severity, suggestion, healthy));
        return vo;
    }

    private String defaultDiagnosisOrderTitle(String diseaseName, String plotName, boolean healthy) {
        String area = StringUtils.hasText(plotName) ? plotName : "生产地块";
        if (healthy) {
            return area + "健康巡检复核";
        }
        return area + diseaseName + "处置工单";
    }

    private String defaultDiagnosisOrderDescription(DiagnosisDetailVO detail, String diseaseName,
                                                    String severity, String suggestion, boolean healthy) {
        String batchText = StringUtils.hasText(detail.getBatchCode()) ? detail.getBatchCode() : "未绑定批次";
        String action = healthy
                ? "建议安排现场复核，确认叶片健康状态、记录环境指标，并保持常规巡检频次。"
                : "请安排现场核查发病范围，清除重病叶或病株，结合通风、控湿、清园和当地植保建议执行处置。";
        return """
                诊断记录：%s
                生产区域：%s / %s / %s
                作物批次：%s
                诊断结果：%s
                严重程度：%s
                系统建议：%s
                执行要求：%s
                """
                .formatted(
                        detail.getRecordNo(),
                        textOrDash(detail.getFarmName()),
                        textOrDash(detail.getGreenhouseName()),
                        textOrDash(detail.getPlotName()),
                        batchText,
                        diseaseName,
                        severity,
                        suggestion,
                        action)
                .trim();
    }

    private String priorityBySeverity(String severity) {
        String value = normalize(severity);
        if ("CRITICAL".equals(value)) {
            return WorkOrderPriority.URGENT.name();
        }
        if ("HIGH".equals(value)) {
            return WorkOrderPriority.HIGH.name();
        }
        if ("LOW".equals(value)) {
            return WorkOrderPriority.LOW.name();
        }
        return WorkOrderPriority.MEDIUM.name();
    }

    private LocalDateTime defaultDueTime(String priority) {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        if (WorkOrderPriority.URGENT.name().equals(priority)) {
            return now.plusDays(1);
        }
        if (WorkOrderPriority.HIGH.name().equals(priority)) {
            return now.plusDays(2);
        }
        if (WorkOrderPriority.LOW.name().equals(priority)) {
            return now.plusDays(5);
        }
        return now.plusDays(3);
    }

    private boolean isHealthyDiagnosis(String diseaseName) {
        if (!StringUtils.hasText(diseaseName)) {
            return false;
        }
        String normalized = diseaseName.trim().toLowerCase(Locale.ROOT);
        return normalized.contains("healthy") || normalized.contains("健康");
    }

    private List<WorkOrderOptionVO> toOptions(WorkOrderSourceType[] values) {
        return Arrays.stream(values).map(item -> new WorkOrderOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<WorkOrderOptionVO> toOptions(WorkOrderType[] values) {
        return Arrays.stream(values).map(item -> new WorkOrderOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<WorkOrderOptionVO> toOptions(WorkOrderPriority[] values) {
        return Arrays.stream(values).map(item -> new WorkOrderOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<WorkOrderOptionVO> toOptions(WorkOrderStatus[] values) {
        return Arrays.stream(values).map(item -> new WorkOrderOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private List<WorkOrderOptionVO> toOptions(WorkOrderProcessAction[] values) {
        return Arrays.stream(values).map(item -> new WorkOrderOptionVO(item.getLabel(), item.getCode())).toList();
    }

    private String firstText(String... values) {
        if (values == null) {
            return null;
        }
        return Arrays.stream(values)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .findFirst()
                .orElse(null);
    }

    private String textOrDash(String value) {
        return StringUtils.hasText(value) ? value : "-";
    }

    private String generateOrderNo() {
        int suffix = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "WO" + LocalDateTime.now().format(ORDER_TIME_FORMAT) + suffix;
    }

    private String normalize(String value) {
        return value == null ? null : value.trim().toUpperCase(Locale.ROOT);
    }

    private record NormalizedOrder(String sourceType, String workType, String priority,
                                   Long farmId, Long greenhouseId, Long plotId,
                                   Long cropBatchId, Long diagnosisRecordId) {
    }
}
