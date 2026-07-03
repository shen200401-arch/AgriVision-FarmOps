package com.lxy.agrivision.workorder.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class WorkOrderPageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;

    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @Positive(message = "地块 ID 必须大于 0")
    private Long plotId;

    @Positive(message = "作物批次 ID 必须大于 0")
    private Long cropBatchId;

    @Positive(message = "诊断记录 ID 必须大于 0")
    private Long diagnosisRecordId;

    @Positive(message = "创建人 ID 必须大于 0")
    private Long creatorId;

    @Positive(message = "负责人 ID 必须大于 0")
    private Long assigneeId;

    private String sourceType;
    private String workType;
    private String priority;
    private String status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
