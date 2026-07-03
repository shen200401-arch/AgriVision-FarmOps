USE agrivision_farmops;

CREATE TABLE IF NOT EXISTS disease_category (
    id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '病害类别主键',
    disease_name        VARCHAR(100) NOT NULL COMMENT '病害名称',
    disease_code        VARCHAR(50) NOT NULL COMMENT '病害编码',
    disease_type        VARCHAR(30) NOT NULL COMMENT '类别：FUNGAL、BACTERIAL、VIRAL、HEALTHY',
    symptom_description VARCHAR(1000) DEFAULT NULL COMMENT '症状描述',
    prevention_advice   VARCHAR(1000) DEFAULT NULL COMMENT '防治建议',
    severity_level      VARCHAR(20) NOT NULL COMMENT '默认严重程度',
    status              TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    sort_order          INT NOT NULL DEFAULT 0 COMMENT '排序',
    create_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted             TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_disease_category_code (disease_code),
    KEY idx_disease_category_status_sort (status, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='病害类别表';

CREATE TABLE IF NOT EXISTS diagnosis_record (
    id                 BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '诊断记录主键',
    record_no          VARCHAR(50) NOT NULL COMMENT '诊断单号',
    farm_id            BIGINT UNSIGNED NOT NULL COMMENT '农场ID',
    greenhouse_id      BIGINT UNSIGNED NOT NULL COMMENT '温室ID',
    plot_id            BIGINT UNSIGNED NOT NULL COMMENT '地块ID',
    crop_batch_id      BIGINT UNSIGNED DEFAULT NULL COMMENT '作物批次ID',
    uploader_id        BIGINT UNSIGNED NOT NULL COMMENT '上传用户ID',
    ai_disease_id      BIGINT UNSIGNED DEFAULT NULL COMMENT 'AI病害类别ID',
    ai_disease_name    VARCHAR(100) DEFAULT NULL COMMENT 'AI病害名称快照',
    ai_confidence      DECIMAL(6,4) DEFAULT NULL COMMENT 'AI置信度，0-1',
    ai_severity        VARCHAR(20) DEFAULT NULL COMMENT 'AI严重程度',
    ai_suggestion      VARCHAR(1000) DEFAULT NULL COMMENT 'AI处理建议',
    final_disease_id   BIGINT UNSIGNED DEFAULT NULL COMMENT '最终病害类别ID',
    final_disease_name VARCHAR(100) DEFAULT NULL COMMENT '最终病害名称快照',
    final_severity     VARCHAR(20) DEFAULT NULL COMMENT '最终严重程度',
    final_suggestion   VARCHAR(1000) DEFAULT NULL COMMENT '最终处理建议',
    status             VARCHAR(30) NOT NULL COMMENT '诊断状态',
    remark             VARCHAR(500) DEFAULT NULL COMMENT '备注',
    create_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted            TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_diagnosis_record_no (record_no),
    KEY idx_diagnosis_record_farm_time (farm_id, create_time),
    KEY idx_diagnosis_record_greenhouse (greenhouse_id),
    KEY idx_diagnosis_record_plot (plot_id),
    KEY idx_diagnosis_record_batch (crop_batch_id),
    KEY idx_diagnosis_record_ai_disease (ai_disease_id),
    KEY idx_diagnosis_record_status_time (status, create_time),
    CONSTRAINT fk_diagnosis_record_farm FOREIGN KEY (farm_id) REFERENCES farm_base (id),
    CONSTRAINT fk_diagnosis_record_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES farm_greenhouse (id),
    CONSTRAINT fk_diagnosis_record_plot FOREIGN KEY (plot_id) REFERENCES farm_plot (id),
    CONSTRAINT fk_diagnosis_record_batch FOREIGN KEY (crop_batch_id) REFERENCES crop_batch (id),
    CONSTRAINT fk_diagnosis_record_uploader FOREIGN KEY (uploader_id) REFERENCES sys_user (id),
    CONSTRAINT fk_diagnosis_record_ai_disease FOREIGN KEY (ai_disease_id) REFERENCES disease_category (id),
    CONSTRAINT fk_diagnosis_record_final_disease FOREIGN KEY (final_disease_id) REFERENCES disease_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='诊断记录表';

CREATE TABLE IF NOT EXISTS diagnosis_image (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '图片主键',
    record_id     BIGINT UNSIGNED NOT NULL COMMENT '诊断记录ID',
    original_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_name     VARCHAR(100) NOT NULL COMMENT '存储文件名',
    file_path     VARCHAR(500) NOT NULL COMMENT '本地绝对路径',
    file_url      VARCHAR(500) NOT NULL COMMENT '访问URL',
    file_size     BIGINT UNSIGNED NOT NULL COMMENT '文件大小（字节）',
    content_type  VARCHAR(100) NOT NULL COMMENT '文件类型',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted       TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_diagnosis_image_file_name (file_name),
    KEY idx_diagnosis_image_record (record_id),
    CONSTRAINT fk_diagnosis_image_record FOREIGN KEY (record_id) REFERENCES diagnosis_record (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='诊断图片表';

CREATE TABLE IF NOT EXISTS diagnosis_review (
    id                     BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '审核主键',
    record_id              BIGINT UNSIGNED NOT NULL COMMENT '诊断记录ID',
    reviewer_id            BIGINT UNSIGNED NOT NULL COMMENT '审核用户ID',
    review_result          VARCHAR(20) NOT NULL COMMENT '结果：PASSED、REJECTED、CORRECTED',
    corrected_disease_id   BIGINT UNSIGNED DEFAULT NULL COMMENT '修正病害类别ID',
    corrected_disease_name VARCHAR(100) DEFAULT NULL COMMENT '修正病害名称快照',
    corrected_severity     VARCHAR(20) DEFAULT NULL COMMENT '修正严重程度',
    corrected_suggestion   VARCHAR(1000) DEFAULT NULL COMMENT '修正处理建议',
    review_comment         VARCHAR(1000) DEFAULT NULL COMMENT '审核意见或驳回原因',
    review_time            DATETIME NOT NULL COMMENT '审核时间',
    create_time            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted                TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    KEY idx_diagnosis_review_record_time (record_id, review_time),
    KEY idx_diagnosis_review_reviewer (reviewer_id),
    CONSTRAINT fk_diagnosis_review_record FOREIGN KEY (record_id) REFERENCES diagnosis_record (id),
    CONSTRAINT fk_diagnosis_review_reviewer FOREIGN KEY (reviewer_id) REFERENCES sys_user (id),
    CONSTRAINT fk_diagnosis_review_disease FOREIGN KEY (corrected_disease_id) REFERENCES disease_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='诊断专家审核表';

INSERT INTO disease_category
    (id, disease_name, disease_code, disease_type, symptom_description, prevention_advice,
     severity_level, status, sort_order, deleted)
VALUES
    (1, 'Early blight', 'EARLY_BLIGHT', 'FUNGAL',
     '叶片出现同心轮纹状褐斑，病斑周围常有黄色晕圈，多从下部叶片开始。',
     '清除病残体，控制田间湿度，合理密植，必要时选用登记杀菌剂轮换防治。', 'MEDIUM', 1, 1, 0),
    (2, 'Late blight', 'LATE_BLIGHT', 'FUNGAL',
     '叶片出现水渍状暗绿色病斑，潮湿时叶背可见白色霉层，扩展速度快。',
     '加强通风降湿，及时移除病叶，避免叶面长时间结露，并按当地植保建议防治。', 'HIGH', 1, 2, 0),
    (3, 'Septoria leaf spot', 'SEPTORIA_LEAF_SPOT', 'FUNGAL',
     '叶片产生大量小型圆斑，中心灰白、边缘深褐，常见黑色小粒点。',
     '轮作并清理病叶，采用滴灌减少叶面湿润，保持通风，必要时进行保护性防治。', 'MEDIUM', 1, 3, 0),
    (4, 'Bacterial spot', 'BACTERIAL_SPOT', 'BACTERIAL',
     '叶、茎和果实出现水渍状小斑，后期变为黑褐色坏死斑。',
     '使用健康种苗，避免带水作业和飞溅传播，消毒工具，并按规范选用细菌性病害药剂。', 'MEDIUM', 1, 4, 0),
    (5, 'Leaf mold', 'LEAF_MOLD', 'FUNGAL',
     '叶面出现淡黄色不规则斑，叶背对应位置形成橄榄绿色至褐色霉层。',
     '降低温室湿度，加强通风，适当疏叶，避免偏施氮肥并及时清除病叶。', 'MEDIUM', 1, 5, 0),
    (6, 'Mosaic virus', 'MOSAIC_VIRUS', 'VIRAL',
     '叶片呈深浅相间花叶、皱缩或畸形，植株生长受抑制。',
     '使用无毒种苗，防治传毒昆虫，操作前后消毒，发现病株及时隔离清除。', 'HIGH', 1, 6, 0),
    (7, 'Yellow leaf curl virus', 'YELLOW_LEAF_CURL_VIRUS', 'VIRAL',
     '新叶黄化、向上卷曲，叶片变小，植株矮化且坐果减少。',
     '选用抗性品种和健康种苗，重点防控烟粉虱，及时移除病株并清除周边杂草。', 'HIGH', 1, 7, 0),
    (8, 'Healthy', 'HEALTHY', 'HEALTHY',
     '叶片颜色和形态正常，未观察到典型病斑、霉层、黄化或畸形症状。',
     '继续保持合理水肥、通风和日常巡检，记录环境变化并关注早期异常。', 'LOW', 1, 8, 0)
ON DUPLICATE KEY UPDATE
    disease_name = VALUES(disease_name), disease_type = VALUES(disease_type),
    symptom_description = VALUES(symptom_description), prevention_advice = VALUES(prevention_advice),
    severity_level = VALUES(severity_level), status = 1, sort_order = VALUES(sort_order), deleted = 0;

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (200, 0, '诊断管理', 'diagnosis', 'DIRECTORY', '/diagnosis', NULL, 20, 1, 0),
    (201, 200, '病害类别', 'diagnosis:disease', 'MENU', '/diagnosis/diseases', NULL, 1, 1, 0),
    (202, 201, '病害查询', 'diagnosis:disease:list', 'BUTTON', '/api/diagnosis/diseases/**', 'GET', 1, 1, 0),
    (203, 201, '病害新增', 'diagnosis:disease:add', 'BUTTON', '/api/diagnosis/diseases', 'POST', 2, 1, 0),
    (204, 201, '病害修改', 'diagnosis:disease:edit', 'BUTTON', '/api/diagnosis/diseases/**', 'PUT', 3, 1, 0),
    (205, 201, '病害删除', 'diagnosis:disease:delete', 'BUTTON', '/api/diagnosis/diseases/**', 'DELETE', 4, 1, 0),
    (206, 201, '病害状态', 'diagnosis:disease:status', 'BUTTON', '/api/diagnosis/diseases/*/status', 'PUT', 5, 1, 0),
    (210, 200, 'AI诊断记录', 'diagnosis:record', 'MENU', '/diagnosis/records', NULL, 2, 1, 0),
    (211, 210, '诊断查询', 'diagnosis:record:list', 'BUTTON', '/api/diagnosis/records/**', 'GET', 1, 1, 0),
    (212, 210, '图片诊断', 'diagnosis:record:upload', 'BUTTON', '/api/diagnosis/records/upload', 'POST', 2, 1, 0),
    (213, 210, '诊断删除', 'diagnosis:record:delete', 'BUTTON', '/api/diagnosis/records/**', 'DELETE', 3, 1, 0),
    (214, 210, '专家审核', 'diagnosis:record:review', 'BUTTON', '/api/diagnosis/records/*/review', 'PUT', 4, 1, 0),
    (215, 210, '人工修正', 'diagnosis:record:correct', 'BUTTON', '/api/diagnosis/records/*/correct', 'PUT', 5, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id), permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type), path = VALUES(path), http_method = VALUES(http_method),
    sort = VALUES(sort), status = 1, deleted = 0;

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'diagnosis' OR p.permission_code LIKE 'diagnosis:%'
WHERE r.role_code = 'ADMIN' AND r.deleted = 0 AND p.deleted = 0;
