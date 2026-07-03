# 第七阶段 A：农事工单管理后端模块

## 1. 模块定位

代码位于 `com.lxy.agrivision.workorder`，用于把农场生产区域、作物批次和诊断记录转化为可跟踪的农事处理任务。

本阶段实现后端主链路：

- 手工创建工单。
- 从诊断记录派生工单。
- 分派负责人。
- 开始处理、完成、取消。
- 查看工单详情和处理轨迹。
- 查询我的工单。

附件、评论和前端页面可放到后续阶段继续增强。

## 2. 初始化数据库

确保已按顺序执行前序脚本后，再执行：

```sql
source E:/Aicoding/claude_/agrivision-farmops-backend/sql/04_workorder_management.sql
```

脚本内容：

- 创建 `work_order` 工单主表。
- 创建 `work_order_process` 工单处理记录表。
- 初始化工单模块 RBAC 权限。
- 将全部工单权限分配给 `ADMIN` 角色。

执行后请重新登录，使 Redis 中的用户权限快照刷新。

## 3. 枚举说明

工单来源 `sourceType`：

- `MANUAL`：手工创建。
- `DIAGNOSIS`：由诊断记录派生。

工单类型 `workType`：

- `DISEASE_CONTROL`：病害防治。
- `IRRIGATION`：灌溉。
- `FERTILIZATION`：施肥。
- `PRUNING`：整枝修剪。
- `HARVEST`：采收。
- `INSPECTION`：巡检。
- `OTHER`：其他。

优先级 `priority`：

- `LOW`
- `MEDIUM`
- `HIGH`
- `URGENT`

状态 `status`：

- `PENDING`：待处理。
- `PROCESSING`：处理中。
- `COMPLETED`：已完成。
- `CANCELLED`：已取消。

## 4. 接口清单

- `GET /api/workorders/page`：分页查询全部工单。
- `GET /api/workorders/my/page`：分页查询当前登录用户负责的工单。
- `GET /api/workorders/{id}`：查询工单详情和处理记录。
- `POST /api/workorders`：新增工单。
- `PUT /api/workorders/{id}`：修改工单。
- `DELETE /api/workorders/{id}`：逻辑删除工单。
- `PUT /api/workorders/{id}/assign`：分派工单。
- `PUT /api/workorders/{id}/start`：开始处理。
- `PUT /api/workorders/{id}/complete`：完成工单。
- `PUT /api/workorders/{id}/cancel`：取消工单。

所有接口统一返回 `Result`；分页接口返回 `PageResult`。

## 5. 手工工单示例

```http
POST /api/workorders
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "title": "番茄病叶清理与通风处理",
  "sourceType": "MANUAL",
  "farmId": 1,
  "greenhouseId": 1,
  "plotId": 1,
  "cropBatchId": 1,
  "assigneeId": 1,
  "workType": "DISEASE_CONTROL",
  "priority": "URGENT",
  "dueTime": "2026-06-26T18:00:00",
  "description": "巡检发现疑似病叶，需要及时清除并加强通风。"
}
```

## 6. 诊断来源工单示例

如果已存在诊断记录，可只传诊断记录 ID，后端会自动继承农场、温室、地块和作物批次信息：

```http
POST /api/workorders
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "title": "根据 AI 诊断结果处理病害叶片",
  "sourceType": "DIAGNOSIS",
  "diagnosisRecordId": 1,
  "assigneeId": 1,
  "workType": "DISEASE_CONTROL",
  "priority": "HIGH",
  "dueTime": "2026-06-26T18:00:00",
  "description": "根据诊断结果安排病叶清理、防治和后续复查。"
}
```

审核驳回的诊断记录不能生成工单。

## 7. 状态流转示例

分派：

```http
PUT /api/workorders/1/assign
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "assigneeId": 1,
  "comment": "分派给温室负责人处理"
}
```

开始处理：

```http
PUT /api/workorders/1/start
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "comment": "已到达地块，开始清理病叶"
}
```

完成：

```http
PUT /api/workorders/1/complete
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "result": "已清除病叶并完成通风消毒",
  "comment": "建议 24 小时后复查"
}
```

取消：

```http
PUT /api/workorders/1/cancel
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "reason": "专家要求重新拍照确认后再派单"
}
```

## 8. 业务规则

- 手工工单必须绑定已启用的农场、温室和地块。
- 作物批次为可选，但一旦填写必须与农场、温室、地块关系一致。
- 诊断来源工单必须绑定有效诊断记录。
- 工单完成或取消后不能再修改、分派或开始处理。
- 处理中工单不能直接删除，需要先完成或取消。
- 每次创建、修改、分派、开始、完成和取消都会写入操作日志；业务状态变化会写入 `work_order_process`。

## 9. Knife4j 与验证

- Knife4j：<http://localhost:8080/doc.html>
- OpenAPI：<http://localhost:8080/v3/api-docs/platform-api>

自动化验证：

```powershell
mvn clean test
mvn clean package
```

`WorkOrderManagementIntegrationTest` 覆盖手工工单完整流转、诊断来源工单、非法参数、终态禁止修改和无权限 403。
