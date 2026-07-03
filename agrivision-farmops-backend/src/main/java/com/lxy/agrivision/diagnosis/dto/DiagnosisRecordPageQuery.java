package com.lxy.agrivision.diagnosis.dto;

import com.lxy.agrivision.common.dto.PageQuery;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Getter
@Setter
public class DiagnosisRecordPageQuery extends PageQuery {

    @Size(max = 100, message = "关键词长度不能超过 100")
    private String keyword;

    @Positive(message = "农场 ID 必须大于 0")
    private Long farmId;

    @Positive(message = "温室 ID 必须大于 0")
    private Long greenhouseId;

    @Positive(message = "地块 ID 必须大于 0")
    private Long plotId;

    @Positive(message = "病害类别 ID 必须大于 0")
    private Long diseaseId;

    private String severity;
    private String status;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
}
