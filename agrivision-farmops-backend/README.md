# AgriVision-FarmOps Backend

智能番茄病害诊断与农事协同管理平台后端。当前已完成基础工程、认证授权与 RBAC，以及第五阶段 A 农场、温室、地块和作物批次管理后端模块。

## 技术基线

- JDK 17
- Spring Boot 3.5.15
- MyBatis-Plus 3.5.15
- MySQL 8
- Redis
- Knife4j 4.5.0 / Springdoc OpenAPI 2.8.17
- Spring Security / JWT 0.12.7
- Maven

## 项目结构

```text
agrivision-farmops-backend
├─ pom.xml
├─ README.md
├─ sql
│  ├─ 00_create_database.sql
│  ├─ 01_rbac_auth.sql
│  └─ 02_farm_management.sql
└─ src
   ├─ main
   │  ├─ java/com/lxy/agrivision
   │  │  ├─ AgriVisionApplication.java
   │  │  ├─ auth                         # 登录、会话、JWT 与认证过滤器
   │  │  ├─ system                       # 用户、角色、权限和日志管理
   │  │  ├─ farm                         # 农场、温室、地块和作物批次
   │  │  ├─ common
   │  │  │  ├─ api
   │  │  │  │  ├─ PageResult.java
   │  │  │  │  ├─ Result.java
   │  │  │  │  └─ ResultCode.java
   │  │  │  └─ controller
   │  │  │     └─ HealthController.java
   │  │  ├─ config
   │  │  │  ├─ CorsConfig.java
   │  │  │  ├─ MybatisPlusConfig.java
   │  │  │  ├─ OpenApiConfig.java
   │  │  │  └─ RedisConfig.java
   │  │  └─ exception
   │  │     ├─ BusinessException.java
   │  │     └─ GlobalExceptionHandler.java
   │  └─ resources
   │     └─ application.yml
   └─ test
      └─ java/com/lxy/agrivision/common/controller
         └─ HealthControllerTest.java
```

后续农场、诊断、工单、知识库和数据集模块尚未生成。现有模块继续按 `controller`、`service`、`service.impl`、`mapper`、`entity`、`dto`、`vo` 分层。

## 初始化 MySQL

依次执行：

```powershell
mysql -uroot -p < sql/00_create_database.sql
mysql -uroot -p agrivision_farmops < sql/01_rbac_auth.sql
```

农场模块继续执行 `sql/02_farm_management.sql`。Windows 下建议在 MySQL 客户端使用 `source`，避免 PowerShell 管道改变脚本中文编码：

```sql
source e:/Aicoding/claude_/agrivision-farmops-backend/sql/02_farm_management.sql
```

第二个脚本会创建 `sys_user`、`sys_role`、`sys_permission`、两张关联表以及登录/操作日志表，并初始化管理员与权限数据。也可以先执行 `sql/00_create_database.sql`，再在 MySQL Workbench 中选中 `agrivision_farmops` 后运行 `sql/01_rbac_auth.sql`。

建库语句为：

```sql
CREATE DATABASE IF NOT EXISTS agrivision_farmops
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;
```

默认连接参数为 `localhost:3306`、用户名 `root`、密码 `123456`。建议通过环境变量覆盖：

```text
MYSQL_URL=jdbc:mysql://localhost:3306/agrivision_farmops?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
MYSQL_USERNAME=root
MYSQL_PASSWORD=你的密码
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=
```

认证与系统管理接口会访问 MySQL 和 Redis，启动前必须保证二者可连接。默认测试账号为 `admin / 123456`。

生产或公开部署时必须通过环境变量替换 JWT 密钥：

```text
JWT_SECRET=至少32字节的随机密钥
JWT_EXPIRATION_SECONDS=7200
```

## IntelliJ IDEA 启动

1. 使用 IDEA 打开 `e:\Aicoding\claude_\agrivision-farmops-backend`，等待 Maven 导入依赖。
2. 在 `File | Project Structure | Project` 中把 Project SDK 与 Language level 设置为 JDK 17。
3. 按本机情况修改 `src/main/resources/application.yml`，或在运行配置中设置上述环境变量。
4. 启动 MySQL、Redis，并依次执行两个 SQL 脚本。
5. 打开 `AgriVisionApplication.java`，点击 `main` 方法旁的运行按钮。
6. 控制台出现 `Started AgriVisionApplication` 即启动成功，默认端口为 `8080`。

也可以在项目根目录执行：

```powershell
mvn clean test
mvn spring-boot:run
```

## 接口测试

浏览器直接访问：

- 健康检查：<http://localhost:8080/api/health>
- Knife4j 文档：<http://localhost:8080/doc.html>
- OpenAPI JSON：<http://localhost:8080/v3/api-docs/platform-api>

项目保留 Knife4j 的 `doc.html` 界面，但关闭其增强扩展；这是因为 Knife4j 4.5.0 内置增强器依赖旧版 Springdoc API，而 Spring Boot 3.5 需要 Springdoc 2.8.x。文档右上角可设置全局 `Bearer Token`。

Apifox 新建 HTTP 请求：

```text
方法：GET
URL：http://localhost:8080/api/health
请求体：无
```

预期 HTTP 状态码为 `200`，响应中的 `code` 为 `200`，`data.status` 为 `UP`。

## 登录与 Token 测试

Apifox 新建登录请求：

```text
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "123456"
}
```

从响应 `data.token` 复制 JWT。随后测试当前用户信息：

```text
GET http://localhost:8080/api/auth/profile
Authorization: Bearer 登录响应中的token
```

登录成功会返回用户信息、`ADMIN` 角色标识和权限标识集合。管理接口同样在请求头携带 Token，例如：

```text
GET http://localhost:8080/api/system/users/page?pageNum=1&pageSize=10
Authorization: Bearer 登录响应中的token
```

退出登录：

```text
POST http://localhost:8080/api/auth/logout
Authorization: Bearer 登录响应中的token
```

退出后再次请求 `/api/auth/profile` 应返回 HTTP `401`，用于验证 Redis 登录状态已失效。缺少接口权限时返回 HTTP `403`。

## RBAC 接口

- 认证：`POST /api/auth/login`、`POST /api/auth/logout`、`GET /api/auth/profile`
- 用户：`/api/system/users`，支持新增、修改、删除、分页、详情和启停
- 角色：`/api/system/roles`，支持新增、修改、删除、分页、详情和分配权限
- 权限：`/api/system/permissions`，支持新增、修改、删除和树形查询
- 日志：`GET /api/system/login-logs/page`、`GET /api/system/operation-logs/page`

写操作会记录操作日志；密码、Token、Authorization 等敏感字段会在日志参数中脱敏。用户、角色或权限发生影响授权的修改时，相关 Redis 登录会话会立即失效，需要重新登录。

## 自动化验证

集成测试依赖本机 MySQL 和 Redis，数据库已按顺序执行 `01_rbac_auth.sql`、`02_farm_management.sql`、`03_diagnosis_management.sql`、`04_workorder_management.sql`、`05_dashboard_overview.sql`、`06_knowledge_base.sql` 和 `07_diagnosis_workorder_linkage.sql` 后运行：

```powershell
mvn clean test
mvn clean package
```

`AuthControllerIntegrationTest` 覆盖默认管理员登录、Token 认证、退出后失效、错误密码和无权限 `403` 场景。

农场模块的接口、权限、枚举和 Apifox 示例见 [docs/farm-management.md](docs/farm-management.md)。

## 第六阶段 A：病害图片与 AI 诊断

执行 `sql/03_diagnosis_management.sql` 后可使用病害类别、图片上传、模拟 AI 诊断、专家审核和人工修正功能。完整接口与 Apifox 示例见 [docs/diagnosis-management.md](docs/diagnosis-management.md)。

## 第七阶段 A：农事工单管理

执行 `sql/04_workorder_management.sql` 和 `sql/07_diagnosis_workorder_linkage.sql` 后可使用农事工单新增、修改、分派、开始处理、完成、取消、详情轨迹、我的工单查询，以及诊断记录一键生成处置工单功能。完整接口与 Apifox 示例见 [docs/workorder-management.md](docs/workorder-management.md)。
