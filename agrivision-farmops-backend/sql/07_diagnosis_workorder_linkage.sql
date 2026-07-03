USE agrivision_farmops;

INSERT INTO sys_permission
    (id, parent_id, permission_name, permission_code, permission_type, path, http_method, sort, status, deleted)
VALUES
    (310, 301, '诊断生成工单', 'workorder:order:diagnosis-create', 'BUTTON', '/api/workorders/diagnosis/*', 'POST', 9, 1, 0)
ON DUPLICATE KEY UPDATE
    parent_id = VALUES(parent_id),
    permission_name = VALUES(permission_name),
    permission_type = VALUES(permission_type),
    path = VALUES(path),
    http_method = VALUES(http_method),
    sort = VALUES(sort),
    status = 1,
    deleted = 0;

INSERT IGNORE INTO sys_role_permission (role_id, permission_id)
SELECT r.id, p.id
FROM sys_role r
JOIN sys_permission p ON p.permission_code = 'workorder:order:diagnosis-create'
WHERE r.role_code = 'ADMIN' AND r.deleted = 0 AND p.deleted = 0;
