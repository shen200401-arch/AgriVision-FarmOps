USE agrivision_farmops;

CREATE TABLE IF NOT EXISTS sys_user (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username        VARCHAR(50) NOT NULL COMMENT '登录账号',
    password        VARCHAR(100) NOT NULL COMMENT 'BCrypt 密码',
    nickname        VARCHAR(50) NOT NULL COMMENT '用户昵称',
    email           VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    phone           VARCHAR(20) DEFAULT NULL COMMENT '手机号',
    avatar          VARCHAR(255) DEFAULT NULL COMMENT '头像地址',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    last_login_ip   VARCHAR(64) DEFAULT NULL COMMENT '最后登录IP',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    KEY idx_sys_user_status (status),
    KEY idx_sys_user_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统用户表';

CREATE TABLE IF NOT EXISTS sys_role (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '角色主键',
    role_name   VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code   VARCHAR(50) NOT NULL COMMENT '角色标识',
    description VARCHAR(255) DEFAULT NULL COMMENT '角色描述',
    status      TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    sort        INT NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (role_code),
    KEY idx_sys_role_status_sort (status, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统角色表';

CREATE TABLE IF NOT EXISTS sys_permission (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '权限主键',
    parent_id       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '父权限ID，0为根节点',
    permission_name VARCHAR(80) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL COMMENT '权限标识',
    permission_type VARCHAR(20) NOT NULL COMMENT '类型：DIRECTORY、MENU、BUTTON、API',
    path            VARCHAR(200) DEFAULT NULL COMMENT '前端路由或接口路径',
    http_method     VARCHAR(10) DEFAULT NULL COMMENT 'HTTP方法',
    icon            VARCHAR(100) DEFAULT NULL COMMENT '菜单图标',
    sort            INT NOT NULL DEFAULT 0 COMMENT '排序',
    status          TINYINT NOT NULL DEFAULT 1 COMMENT '状态：1启用，0禁用',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted         TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_permission_code (permission_code),
    KEY idx_sys_permission_parent_sort (parent_id, sort),
    KEY idx_sys_permission_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统权限表';

CREATE TABLE IF NOT EXISTS sys_user_role (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    role_id     BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_role (user_id, role_id),
    KEY idx_sys_user_role_role_id (role_id),
    CONSTRAINT fk_sys_user_role_user FOREIGN KEY (user_id) REFERENCES sys_user (id),
    CONSTRAINT fk_sys_user_role_role FOREIGN KEY (role_id) REFERENCES sys_role (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户角色关联表';

CREATE TABLE IF NOT EXISTS sys_role_permission (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id       BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    permission_id BIGINT UNSIGNED NOT NULL COMMENT '权限ID',
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_permission (role_id, permission_id),
    KEY idx_sys_role_permission_permission_id (permission_id),
    CONSTRAINT fk_sys_role_permission_role FOREIGN KEY (role_id) REFERENCES sys_role (id),
    CONSTRAINT fk_sys_role_permission_permission FOREIGN KEY (permission_id) REFERENCES sys_permission (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色权限关联表';

CREATE TABLE IF NOT EXISTS sys_login_log (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50) NOT NULL COMMENT '登录账号',
    login_ip    VARCHAR(64) DEFAULT NULL COMMENT '登录IP',
    user_agent  VARCHAR(500) DEFAULT NULL COMMENT '浏览器标识',
    status      TINYINT NOT NULL COMMENT '结果：1成功，0失败',
    message     VARCHAR(255) DEFAULT NULL COMMENT '结果说明',
    login_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (id),
    KEY idx_sys_login_log_username (username),
    KEY idx_sys_login_log_status_time (status, login_time),
    KEY idx_sys_login_log_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='登录日志表';

CREATE TABLE IF NOT EXISTS sys_operation_log (
    id             BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    module         VARCHAR(50) NOT NULL COMMENT '业务模块',
    operation      VARCHAR(100) NOT NULL COMMENT '操作说明',
    method_name    VARCHAR(255) DEFAULT NULL COMMENT 'Java方法',
    request_method VARCHAR(10) DEFAULT NULL COMMENT 'HTTP方法',
    request_uri    VARCHAR(255) DEFAULT NULL COMMENT '请求路径',
    operator_id    BIGINT UNSIGNED DEFAULT NULL COMMENT '操作用户ID',
    operator_name  VARCHAR(50) DEFAULT NULL COMMENT '操作账号',
    operation_ip   VARCHAR(64) DEFAULT NULL COMMENT '操作IP',
    request_params TEXT COMMENT '请求参数',
    result_summary VARCHAR(500) DEFAULT NULL COMMENT '结果摘要',
    status         TINYINT NOT NULL COMMENT '结果：1成功，0失败',
    error_message  VARCHAR(1000) DEFAULT NULL COMMENT '异常信息',
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    cost_ms        BIGINT NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
    PRIMARY KEY (id),
    KEY idx_sys_operation_log_operator (operator_name),
    KEY idx_sys_operation_log_module_time (module, operation_time),
    KEY idx_sys_operation_log_status_time (status, operation_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='操作日志表';

INSERT INTO sys_user
    (id, username, password, nickname, email, status, deleted)
VALUES
    (1, 'admin', '$2a$10$f0DmjMuWGWyMmSMNdKNU2u3cAmWuSCJQlKf14UNSKarhRzdlJxD0e', '系统管理员', 'admin@agrivision.local', 1, 0)
ON DUPLICATE KEY UPDATE
    password = VALUES(password), nickname = VALUES(nickname), status = 1, deleted = 0;

INSERT INTO sys_role
    (id, role_name, role_code, description, status, sort, deleted)
VALUES
    (1, '超级管理员', 'ADMIN', '拥有平台全部后台管理权限', 1, 1, 0)
ON DUPLICATE KEY UPDATE
    role_name = VALUES(role_name), description = VALUES(description), status = 1, deleted = 0;

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (1, 0, '系统管理', 'system', 'DIRECTORY', '/system', NULL, 1, 1, 0),
    (2, 1, '用户管理', 'system:user', 'MENU', '/system/users', NULL, 1, 1, 0),
    (3, 2, '用户查询', 'system:user:list', 'BUTTON', '/api/system/users/**', 'GET', 1, 1, 0),
    (4, 2, '用户新增', 'system:user:add', 'BUTTON', '/api/system/users', 'POST', 2, 1, 0),
    (5, 2, '用户修改', 'system:user:edit', 'BUTTON', '/api/system/users/**', 'PUT', 3, 1, 0),
    (6, 2, '用户删除', 'system:user:delete', 'BUTTON', '/api/system/users/**', 'DELETE', 4, 1, 0),
    (7, 2, '用户状态', 'system:user:status', 'BUTTON', '/api/system/users/*/status', 'PUT', 5, 1, 0),
    (8, 1, '角色管理', 'system:role', 'MENU', '/system/roles', NULL, 2, 1, 0),
    (9, 8, '角色查询', 'system:role:list', 'BUTTON', '/api/system/roles/**', 'GET', 1, 1, 0),
    (10, 8, '角色新增', 'system:role:add', 'BUTTON', '/api/system/roles', 'POST', 2, 1, 0),
    (11, 8, '角色修改', 'system:role:edit', 'BUTTON', '/api/system/roles/**', 'PUT', 3, 1, 0),
    (12, 8, '角色删除', 'system:role:delete', 'BUTTON', '/api/system/roles/**', 'DELETE', 4, 1, 0),
    (13, 8, '分配权限', 'system:role:assign', 'BUTTON', '/api/system/roles/*/permissions', 'PUT', 5, 1, 0),
    (14, 1, '权限管理', 'system:permission', 'MENU', '/system/permissions', NULL, 3, 1, 0),
    (15, 14, '权限查询', 'system:permission:list', 'BUTTON', '/api/system/permissions/**', 'GET', 1, 1, 0),
    (16, 14, '权限新增', 'system:permission:add', 'BUTTON', '/api/system/permissions', 'POST', 2, 1, 0),
    (17, 14, '权限修改', 'system:permission:edit', 'BUTTON', '/api/system/permissions/**', 'PUT', 3, 1, 0),
    (18, 14, '权限删除', 'system:permission:delete', 'BUTTON', '/api/system/permissions/**', 'DELETE', 4, 1, 0),
    (19, 1, '登录日志', 'system:login-log', 'MENU', '/system/login-logs', NULL, 4, 1, 0),
    (20, 19, '登录日志查询', 'system:login-log:list', 'BUTTON', '/api/system/login-logs/**', 'GET', 1, 1, 0),
    (21, 1, '操作日志', 'system:operation-log', 'MENU', '/system/operation-logs', NULL, 5, 1, 0),
    (22, 21, '操作日志查询', 'system:operation-log:list', 'BUTTON', '/api/system/operation-logs/**', 'GET', 1, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id), permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type), path = VALUES(path),
    http_method = VALUES(http_method), sort = VALUES(sort), status = 1, deleted = 0;

INSERT IGNORE INTO sys_user_role (id, user_id, role_id) VALUES (1, 1, 1);

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT 1, id FROM sys_permission WHERE deleted = 0;
