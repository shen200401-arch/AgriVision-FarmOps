USE agrivision_farmops;

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (400, 0, '数据驾驶舱', 'dashboard', 'MENU', '/dashboard', NULL, 1, 1, 0),
    (401, 400, '驾驶舱总览', 'dashboard:view', 'BUTTON', '/api/dashboard/overview', 'GET', 1, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id), permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type), path = VALUES(path), http_method = VALUES(http_method),
    sort = VALUES(sort), status = 1, deleted = 0;

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'dashboard' OR p.permission_code LIKE 'dashboard:%'
WHERE r.role_code = 'ADMIN' AND r.deleted = 0 AND p.deleted = 0;
