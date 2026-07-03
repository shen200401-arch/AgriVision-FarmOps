# 第六阶段 A：病害图片上传与 AI 诊断

## 1. 模块说明

代码位于 `com.lxy.agrivision.diagnosis`，包含病害类别、诊断记录、诊断图片、专家审核、文件存储和模拟 AI 服务。

当前 `AiDiagnosisService` 的实现为 `MockAiDiagnosisService`。后续接入 Python FastAPI 时，可新增一个实现类，通过配置切换，无需修改 Controller 和诊断业务流程。

诊断状态：

- `UPLOADED`：记录和图片已保存。
- `AI_FINISHED`：AI 已完成识别的中间状态。
- `REVIEW_PENDING`：等待专家审核。
- `REVIEW_PASSED`：审核通过或已人工修正。
- `REVIEW_REJECTED`：审核驳回。

严重程度：`LOW`、`MEDIUM`、`HIGH`、`CRITICAL`。

## 2. 初始化数据库

先确保已执行前序脚本，再在 MySQL 客户端执行：

```sql
source e:/Aicoding/claude_/agrivision-farmops-backend/sql/03_diagnosis_management.sql
```

脚本将完成以下内容：

- 创建 `disease_category`、`diagnosis_record`、`diagnosis_image`、`diagnosis_review`。
- 初始化 8 个病害类别，包括 Healthy。
- 初始化 13 条诊断模块 RBAC 权限。
- 把全部诊断权限分配给 `ADMIN` 角色。

脚本可重复执行。执行后需要重新登录，以刷新 Redis 中的管理员权限快照。

## 3. 文件上传配置

默认配置位于 `application.yml`：

```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 50MB

app:
  file:
    diagnosis-upload-dir: ${DIAGNOSIS_UPLOAD_DIR:uploads/diagnosis}
    diagnosis-public-path: /api/files/diagnosis
    max-diagnosis-file-size: 10485760
    max-diagnosis-file-count: 5
```

相对路径以项目启动目录为基准。生产环境建议通过 `DIAGNOSIS_UPLOAD_DIR` 指向独立的绝对目录。

系统同时校验扩展名、Content-Type 和文件头，只允许 `jpg`、`jpeg`、`png`、`webp`。保存文件使用 UUID 名称，图片访问接口只接受 UUID 文件名，避免目录穿越。

## 4. 接口清单

病害类别：

- `GET /api/diagnosis/diseases/page`
- `GET /api/diagnosis/diseases/{id}`
- `POST /api/diagnosis/diseases`
- `PUT /api/diagnosis/diseases/{id}`
- `DELETE /api/diagnosis/diseases/{id}`
- `PUT /api/diagnosis/diseases/{id}/status`
- `GET /api/diagnosis/diseases/enabled`

诊断记录：

- `POST /api/diagnosis/records/upload`
- `GET /api/diagnosis/records/page`
- `GET /api/diagnosis/records/{id}`
- `DELETE /api/diagnosis/records/{id}`
- `PUT /api/diagnosis/records/{id}/review`
- `PUT /api/diagnosis/records/{id}/correct`

图片：

- `GET /api/files/diagnosis/{fileName}`

图片 URL 可直接用于浏览器或 `<img>`，不要求 Bearer Token；文件名必须来自诊断详情返回值。

## 5. 登录与 Token

```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

后续管理接口添加：

```text
Authorization: Bearer 登录响应中的 token
```

## 6. Apifox 上传示例

请求：`POST http://localhost:8080/api/diagnosis/records/upload`

Body 选择 `form-data`：

| 参数 | 类型 | Content-Type | 值 |
| --- | --- | --- | --- |
| request | Text/JSON | application/json | 下方 JSON |
| files | File | 图片实际类型 | 选择一张图片，可添加多个同名 files |

```json
{
  "farmId": 1,
  "greenhouseId": 1,
  "plotId": 1,
  "cropBatchId": 1,
  "remark": "北侧第三株叶片出现褐色斑点"
}
```

PowerShell 中可调用系统自带的 `curl.exe`：

```powershell
curl.exe -X POST "http://localhost:8080/api/diagnosis/records/upload" `
  -H "Authorization: Bearer YOUR_TOKEN" `
  -F 'request={"farmId":1,"greenhouseId":1,"plotId":1,"cropBatchId":1,"remark":"现场巡检"};type=application/json' `
  -F "files=@E:\pictures\tomato-leaf.jpg;type=image/jpeg"
```

成功后 `data` 为诊断记录 ID，记录状态为 `REVIEW_PENDING`。

## 7. 查询与审核示例

分页查询：

```http
GET /api/diagnosis/records/page?pageNum=1&pageSize=10&farmId=1&status=REVIEW_PENDING
Authorization: Bearer YOUR_TOKEN
```

审核通过并确认或修正结果：

```http
PUT /api/diagnosis/records/1/review
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "reviewResult": "PASSED",
  "correctedDiseaseId": 2,
  "correctedSeverity": "HIGH",
  "correctedSuggestion": "立即隔离病株，加强通风降湿并按植保规范处理。",
  "reviewComment": "专家复核为晚疫病"
}
```

审核驳回：

```json
{
  "reviewResult": "REJECTED",
  "reviewComment": "图片模糊，请重新拍摄叶片正反面。"
}
```

人工修正：

```http
PUT /api/diagnosis/records/1/correct
Authorization: Bearer YOUR_TOKEN
Content-Type: application/json

{
  "diseaseId": 8,
  "severity": "LOW",
  "suggestion": "叶片健康，继续日常巡检。",
  "comment": "人工复核未发现典型病斑"
}
```

## 8. Knife4j 与验证

启动后访问：

- Knife4j：<http://localhost:8080/doc.html>
- OpenAPI：<http://localhost:8080/v3/api-docs/platform-api>
- 健康检查：<http://localhost:8080/api/health>

Knife4j 右上角填写 `Bearer Token` 后，可在“病害类别管理”和“病害图片与 AI 诊断”分组中测试接口。

自动化验证：

```powershell
mvn clean test
mvn clean package
```

`DiagnosisManagementIntegrationTest` 覆盖病害类别 CRUD、合法与非法图片、模拟 AI、详情、图片访问、专家审核、人工修正、分页、删除和无权限 403。

## 9. 本阶段修改的公共文件

- `application.yml`：新增 multipart 和诊断文件目录配置。
- `MybatisPlusConfig`：扫描 diagnosis Mapper。
- `SecurityConfig`：放行只读图片访问路径。
- `GlobalExceptionHandler`：处理上传大小超限和 multipart 错误。
- `OperationLogAspect`：上传日志只记录文件元数据，不序列化文件内容。
- `.gitignore`：忽略本地 `uploads` 目录。
