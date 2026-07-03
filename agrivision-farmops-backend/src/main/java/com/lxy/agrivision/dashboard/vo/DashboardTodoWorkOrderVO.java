package com.lxy.agrivision.dashboard.vo;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class DashboardTodoWorkOrderVO {

    private Long id;
    private String orderNo;
    private String title;
    private String priority;
    private String status;
    private String workType;
    private String farmName;
    private String greenhouseName;
    private String plotName;
    private String assigneeName;
    private LocalDateTime dueTime;
    private LocalDateTime createTime;
}
