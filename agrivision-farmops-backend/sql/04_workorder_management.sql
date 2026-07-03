USE agrivision_farmops;

CREATE TABLE IF NOT EXISTS work_order (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '工单主键',
    order_no            VARCHAR(50) NOT NULL COMMENT '工单编号',
    title               VARCHAR(120) NOT NULL COMMENT '工单标题',
    source_type         VARCHAR(30) NOT NULL DEFAULT 'MANUAL' COMMENT '来源：MANUAL、DIAGNOSIS',
    diagnosis_record_id BIGINT UNSIGNED DEFAULT NULL COMMENT '关联诊断记录ID',
    farm_id             BIGINT UNSIGNED NOT NULL COMMENT '农场ID',
    greenhouse_id       BIGINT UNSIGNED NOT NULL COMMENT '温室ID',
    plot_id             BIGINT UNSIGNED NOT NULL COMMENT '地块ID',
    crop_batch_id       BIGINT UNSIGNED DEFAULT NULL COMMENT '作物批次ID',
    creator_id          BIGINT UNSIGNED NOT NULL COMMENT '创建人ID',
    assignee_id         BIGINT UNSIGNED DEFAULT NULL COMMENT '负责人ID',
    work_type           VARCHAR(30) NOT NULL COMMENT '工单类型',
    priority            VARCHAR(20) NOT NULL COMMENT '优先级',
    status              VARCHAR(30) NOT NULL COMMENT '状态',
    due_time            DATETIME DEFAULT NULL COMMENT '计划完成时间',
    completed_time      DATETIME DEFAULT NULL COMMENT '实际完成时间',
    description         VARCHAR(1000) NOT NULL COMMENT '任务说明',
    result              VARCHAR(1000) DEFAULT NULL COMMENT '处理结果',
    cancel_reason       VARCHAR(500) DEFAULT NULL COMMENT '取消原因',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_work_order_no (order_no),
    KEY idx_work_order_area (farm_id, greenhouse_id, plot_id),
    KEY idx_work_order_batch (crop_batch_id),
    KEY idx_work_order_diagnosis (diagnosis_record_id),
    KEY idx_work_order_creator (creator_id),
    KEY idx_work_order_assignee_status (assignee_id, status),
    KEY idx_work_order_status_time (status, create_time),
    CONSTRAINT fk_work_order_farm FOREIGN KEY (farm_id) REFERENCES farm_base (id),
    CONSTRAINT fk_work_order_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES farm_greenhouse (id),
    CONSTRAINT fk_work_order_plot FOREIGN KEY (plot_id) REFERENCES farm_plot (id),
    CONSTRAINT fk_work_order_batch FOREIGN KEY (crop_batch_id) REFERENCES crop_batch (id),
    CONSTRAINT fk_work_order_diagnosis FOREIGN KEY (diagnosis_record_id) REFERENCES diagnosis_record (id),
    CONSTRAINT fk_work_order_creator FOREIGN KEY (creator_id) REFERENCES sys_user (id),
    CONSTRAINT fk_work_order_assignee FOREIGN KEY (assignee_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='农事工单表';

CREATE TABLE IF NOT EXISTS work_order_process (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '处理记录主键',
    work_order_id   BIGINT UNSIGNED NOT NULL COMMENT '工单ID',
    operator_id     BIGINT UNSIGNED NOT NULL COMMENT '操作人ID',
    action_type     VARCHAR(30) NOT NULL COMMENT '动作类型',
    from_status     VARCHAR(30) DEFAULT NULL COMMENT '变更前状态',
    to_status       VARCHAR(30) DEFAULT NULL COMMENT '变更后状态',
    process_content VARCHAR(1000) NOT NULL COMMENT '处理说明',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    KEY idx_work_order_process_order_time (work_order_id, create_time),
    KEY idx_work_order_process_operator (operator_id),
    CONSTRAINT fk_work_order_process_order FOREIGN KEY (work_order_id) REFERENCES work_order (id),
    CONSTRAINT fk_work_order_process_operator FOREIGN KEY (operator_id) REFERENCES sys_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='农事工单处理记录表';

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (300, 0, '农事工单', 'workorder', 'DIRECTORY', '/workorders', NULL, 30, 1, 0),
    (301, 300, '工单管理', 'workorder:order', 'MENU', '/workorders/orders', NULL, 1, 1, 0),
    (302, 301, '工单查询', 'workorder:order:list', 'BUTTON', '/api/workorders/**', 'GET', 1, 1, 0),
    (303, 301, '工单新增', 'workorder:order:add', 'BUTTON', '/api/workorders', 'POST', 2, 1, 0),
    (304, 301, '工单修改', 'workorder:order:edit', 'BUTTON', '/api/workorders/**', 'PUT', 3, 1, 0),
    (305, 301, '工单删除', 'workorder:order:delete', 'BUTTON', '/api/workorders/**', 'DELETE', 4, 1, 0),
    (306, 301, '工单分派', 'workorder:order:assign', 'BUTTON', '/api/workorders/*/assign', 'PUT', 5, 1, 0),
    (307, 301, '开始处理', 'workorder:order:start', 'BUTTON', '/api/workorders/*/start', 'PUT', 6, 1, 0),
    (308, 301, '完成工单', 'workorder:order:complete', 'BUTTON', '/api/workorders/*/complete', 'PUT', 7, 1, 0),
    (309, 301, '取消工单', 'workorder:order:cancel', 'BUTTON', '/api/workorders/*/cancel', 'PUT', 8, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id), permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type), path = VALUES(path), http_method = VALUES(http_method),
    sort = VALUES(sort), status = 1, deleted = 0;

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'workorder' OR p.permission_code LIKE 'workorder:%'
WHERE r.role_code = 'ADMIN' AND r.deleted = 0 AND p.deleted = 0;
