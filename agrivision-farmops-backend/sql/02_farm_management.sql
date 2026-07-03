USE agrivision_farmops;

CREATE TABLE IF NOT EXISTS farm_base (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '农场主键',
    farm_name     VARCHAR(100) NOT NULL COMMENT '农场名称',
    farm_code     VARCHAR(50) NOT NULL COMMENT '农场编码',
    province      VARCHAR(50) DEFAULT NULL COMMENT '省份',
    city          VARCHAR(50) DEFAULT NULL COMMENT '城市',
    district      VARCHAR(50) DEFAULT NULL COMMENT '区县',
    address       VARCHAR(255) DEFAULT NULL COMMENT '详细地址',
    manager_name  VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    manager_phone VARCHAR(20) DEFAULT NULL COMMENT '负责人电话',
    area_mu       DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '面积（亩）',
    description   VARCHAR(500) DEFAULT NULL COMMENT '描述',
    status        TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_base_code (farm_code),
    KEY idx_farm_base_name (farm_name),
    KEY idx_farm_base_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='农场基地表';

CREATE TABLE IF NOT EXISTS farm_greenhouse (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '温室主键',
    farm_id         BIGINT UNSIGNED NOT NULL COMMENT '所属农场ID',
    greenhouse_name VARCHAR(100) NOT NULL COMMENT '温室名称',
    greenhouse_code VARCHAR(50) NOT NULL COMMENT '温室编码',
    greenhouse_type VARCHAR(50) DEFAULT NULL COMMENT '温室类型',
    area_mu         DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '面积（亩）',
    manager_name    VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    description     VARCHAR(500) DEFAULT NULL COMMENT '描述',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_greenhouse_code (greenhouse_code),
    KEY idx_farm_greenhouse_farm_status (farm_id, status),
    CONSTRAINT fk_farm_greenhouse_farm FOREIGN KEY (farm_id) REFERENCES farm_base (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='温室表';

CREATE TABLE IF NOT EXISTS farm_plot (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '地块主键',
    farm_id         BIGINT UNSIGNED NOT NULL COMMENT '所属农场ID',
    greenhouse_id   BIGINT UNSIGNED NOT NULL COMMENT '所属温室ID',
    plot_name       VARCHAR(100) NOT NULL COMMENT '地块名称',
    plot_code       VARCHAR(50) NOT NULL COMMENT '地块编码',
    area_mu         DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '面积（亩）',
    soil_type       VARCHAR(50) DEFAULT NULL COMMENT '土壤类型',
    irrigation_type VARCHAR(50) DEFAULT NULL COMMENT '灌溉方式',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    description     VARCHAR(500) DEFAULT NULL COMMENT '描述',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_farm_plot_code (plot_code),
    KEY idx_farm_plot_farm (farm_id),
    KEY idx_farm_plot_greenhouse_status (greenhouse_id, status),
    CONSTRAINT fk_farm_plot_farm FOREIGN KEY (farm_id) REFERENCES farm_base (id),
    CONSTRAINT fk_farm_plot_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES farm_greenhouse (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='地块表';

CREATE TABLE IF NOT EXISTS crop_batch (
    id                    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '批次主键',
    farm_id               BIGINT UNSIGNED NOT NULL COMMENT '所属农场ID',
    greenhouse_id         BIGINT UNSIGNED NOT NULL COMMENT '所属温室ID',
    plot_id               BIGINT UNSIGNED NOT NULL COMMENT '所属地块ID',
    crop_name             VARCHAR(50) NOT NULL COMMENT '作物名称',
    variety               VARCHAR(100) NOT NULL COMMENT '品种',
    batch_code            VARCHAR(50) NOT NULL COMMENT '批次编码',
    planting_date         DATE NOT NULL COMMENT '种植日期',
    expected_harvest_date DATE NOT NULL COMMENT '预计采收日期',
    growth_stage          VARCHAR(30) NOT NULL COMMENT '生育阶段',
    status                VARCHAR(30) NOT NULL COMMENT '批次状态',
    description           VARCHAR(500) DEFAULT NULL COMMENT '描述',
    create_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted               TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_crop_batch_code (batch_code),
    KEY idx_crop_batch_farm (farm_id),
    KEY idx_crop_batch_greenhouse (greenhouse_id),
    KEY idx_crop_batch_plot_status (plot_id, status),
    KEY idx_crop_batch_planting_date (planting_date),
    CONSTRAINT fk_crop_batch_farm FOREIGN KEY (farm_id) REFERENCES farm_base (id),
    CONSTRAINT fk_crop_batch_greenhouse FOREIGN KEY (greenhouse_id) REFERENCES farm_greenhouse (id),
    CONSTRAINT fk_crop_batch_plot FOREIGN KEY (plot_id) REFERENCES farm_plot (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='作物批次表';

INSERT INTO farm_base
    (id, farm_name, farm_code, province, city, district, address, manager_name, manager_phone, area_mu, description, status, deleted)
VALUES
    (1, '北京智慧番茄示范基地', 'FARM-BJ-001', '北京市', '北京市', '昌平区', '兴寿镇农业科技园', '张明', '13800000001', 120.50, 'AgriVision 默认演示农场', 1, 0)
ON DUPLICATE KEY UPDATE
    farm_name = VALUES(farm_name), province = VALUES(province), city = VALUES(city), district = VALUES(district),
    address = VALUES(address), manager_name = VALUES(manager_name), manager_phone = VALUES(manager_phone),
    area_mu = VALUES(area_mu), description = VALUES(description), status = 1, deleted = 0;

INSERT INTO farm_greenhouse
    (id, farm_id, greenhouse_name, greenhouse_code, greenhouse_type, area_mu, manager_name, status, description, deleted)
VALUES
    (1, 1, '智能玻璃温室 A1', 'GH-BJ-001', 'GLASS', 12.80, '李华', 1, '配备环境传感器与水肥一体化设备', 0)
ON DUPLICATE KEY UPDATE
    farm_id = VALUES(farm_id), greenhouse_name = VALUES(greenhouse_name), greenhouse_type = VALUES(greenhouse_type),
    area_mu = VALUES(area_mu), manager_name = VALUES(manager_name), status = 1,
    description = VALUES(description), deleted = 0;

INSERT INTO farm_plot
    (id, farm_id, greenhouse_id, plot_name, plot_code, area_mu, soil_type, irrigation_type, status, description, deleted)
VALUES
    (1, 1, 1, 'A1-东区番茄地块', 'PLOT-BJ-001', 5.60, '壤土', 'DRIP', 1, '默认番茄种植示范地块', 0)
ON DUPLICATE KEY UPDATE
    farm_id = VALUES(farm_id), greenhouse_id = VALUES(greenhouse_id), plot_name = VALUES(plot_name),
    area_mu = VALUES(area_mu), soil_type = VALUES(soil_type), irrigation_type = VALUES(irrigation_type),
    status = 1, description = VALUES(description), deleted = 0;

INSERT INTO crop_batch
    (id, farm_id, greenhouse_id, plot_id, crop_name, variety, batch_code, planting_date,
     expected_harvest_date, growth_stage, status, description, deleted)
VALUES
    (1, 1, 1, 1, '番茄', '普罗旺斯', 'TOM-2026-001', '2026-03-15', '2026-07-20',
     'FRUITING', 'GROWING', '2026 年春季默认演示批次', 0)
ON DUPLICATE KEY UPDATE
    farm_id = VALUES(farm_id), greenhouse_id = VALUES(greenhouse_id), plot_id = VALUES(plot_id),
    crop_name = VALUES(crop_name), variety = VALUES(variety), planting_date = VALUES(planting_date),
    expected_harvest_date = VALUES(expected_harvest_date), growth_stage = VALUES(growth_stage),
    status = VALUES(status), description = VALUES(description), deleted = 0;

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (100, 0, '农场管理', 'farm', 'DIRECTORY', '/farm', NULL, 10, 1, 0),
    (101, 100, '农场基地', 'farm:base', 'MENU', '/farm/bases', NULL, 1, 1, 0),
    (102, 101, '农场查询', 'farm:base:list', 'BUTTON', '/api/farm/bases/**', 'GET', 1, 1, 0),
    (103, 101, '农场新增', 'farm:base:add', 'BUTTON', '/api/farm/bases', 'POST', 2, 1, 0),
    (104, 101, '农场修改', 'farm:base:edit', 'BUTTON', '/api/farm/bases/**', 'PUT', 3, 1, 0),
    (105, 101, '农场删除', 'farm:base:delete', 'BUTTON', '/api/farm/bases/**', 'DELETE', 4, 1, 0),
    (106, 101, '农场状态', 'farm:base:status', 'BUTTON', '/api/farm/bases/*/status', 'PUT', 5, 1, 0),
    (110, 100, '温室管理', 'farm:greenhouse', 'MENU', '/farm/greenhouses', NULL, 2, 1, 0),
    (111, 110, '温室查询', 'farm:greenhouse:list', 'BUTTON', '/api/farm/greenhouses/**', 'GET', 1, 1, 0),
    (112, 110, '温室新增', 'farm:greenhouse:add', 'BUTTON', '/api/farm/greenhouses', 'POST', 2, 1, 0),
    (113, 110, '温室修改', 'farm:greenhouse:edit', 'BUTTON', '/api/farm/greenhouses/**', 'PUT', 3, 1, 0),
    (114, 110, '温室删除', 'farm:greenhouse:delete', 'BUTTON', '/api/farm/greenhouses/**', 'DELETE', 4, 1, 0),
    (115, 110, '温室状态', 'farm:greenhouse:status', 'BUTTON', '/api/farm/greenhouses/*/status', 'PUT', 5, 1, 0),
    (120, 100, '地块管理', 'farm:plot', 'MENU', '/farm/plots', NULL, 3, 1, 0),
    (121, 120, '地块查询', 'farm:plot:list', 'BUTTON', '/api/farm/plots/**', 'GET', 1, 1, 0),
    (122, 120, '地块新增', 'farm:plot:add', 'BUTTON', '/api/farm/plots', 'POST', 2, 1, 0),
    (123, 120, '地块修改', 'farm:plot:edit', 'BUTTON', '/api/farm/plots/**', 'PUT', 3, 1, 0),
    (124, 120, '地块删除', 'farm:plot:delete', 'BUTTON', '/api/farm/plots/**', 'DELETE', 4, 1, 0),
    (125, 120, '地块状态', 'farm:plot:status', 'BUTTON', '/api/farm/plots/*/status', 'PUT', 5, 1, 0),
    (130, 100, '作物批次', 'farm:crop-batch', 'MENU', '/farm/crop-batches', NULL, 4, 1, 0),
    (131, 130, '批次查询', 'farm:crop-batch:list', 'BUTTON', '/api/farm/crop-batches/**', 'GET', 1, 1, 0),
    (132, 130, '批次新增', 'farm:crop-batch:add', 'BUTTON', '/api/farm/crop-batches', 'POST', 2, 1, 0),
    (133, 130, '批次修改', 'farm:crop-batch:edit', 'BUTTON', '/api/farm/crop-batches/**', 'PUT', 3, 1, 0),
    (134, 130, '批次删除', 'farm:crop-batch:delete', 'BUTTON', '/api/farm/crop-batches/**', 'DELETE', 4, 1, 0),
    (135, 130, '批次状态', 'farm:crop-batch:status', 'BUTTON', '/api/farm/crop-batches/*/status', 'PUT', 5, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id), permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type), path = VALUES(path), http_method = VALUES(http_method),
    sort = VALUES(sort), status = 1, deleted = 0;

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'farm' OR p.permission_code LIKE 'farm:%'
WHERE r.role_code = 'ADMIN' AND r.deleted = 0 AND p.deleted = 0;
