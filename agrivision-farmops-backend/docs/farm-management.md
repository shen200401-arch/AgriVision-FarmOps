# 农场与地块管理模块

第五阶段 A 仅增加后端 `com.lxy.agrivision.farm` 模块，不包含前端、病害诊断、工单、知识库或数据集代码。

## 数据库初始化

先完成 `00_create_database.sql` 和 `01_rbac_auth.sql`，再通过 MySQL Workbench 打开并执行 `sql/02_farm_management.sql`。也可以在 MySQL 客户端执行：

```sql
source e:/Aicoding/claude_/agrivision-farmops-backend/sql/02_farm_management.sql
```

脚本创建以下表并写入一套番茄基地演示数据：

- `farm_base`：农场基地
- `farm_greenhouse`：温室
- `farm_plot`：地块
- `crop_batch`：作物批次

脚本同时初始化 `farm:*` 权限并分配给 `ADMIN`。脚本执行后，旧 Token 不包含新权限，需要退出并使用 `admin / 123456` 重新登录。

## 状态枚举

- 通用启用状态：`0` 禁用，`1` 启用
- 批次状态：`PLANNED`、`GROWING`、`HARVESTED`、`TERMINATED`
- 生育阶段：`SEEDLING`、`VEGETATIVE`、`FLOWERING`、`FRUITING`、`RIPENING`、`HARVESTED`

## 接口与权限

| 模块 | 接口前缀 | 查询 | 新增 | 修改 | 删除 | 状态 |
|---|---|---|---|---|---|---|
| 农场 | `/api/farm/bases` | `farm:base:list` | `farm:base:add` | `farm:base:edit` | `farm:base:delete` | `farm:base:status` |
| 温室 | `/api/farm/greenhouses` | `farm:greenhouse:list` | `farm:greenhouse:add` | `farm:greenhouse:edit` | `farm:greenhouse:delete` | `farm:greenhouse:status` |
| 地块 | `/api/farm/plots` | `farm:plot:list` | `farm:plot:add` | `farm:plot:edit` | `farm:plot:delete` | `farm:plot:status` |
| 批次 | `/api/farm/crop-batches` | `farm:crop-batch:list` | `farm:crop-batch:add` | `farm:crop-batch:edit` | `farm:crop-batch:delete` | `farm:crop-batch:status` |

四个模块均提供 `/page`、`/{id}`、`POST`、`PUT /{id}`、`DELETE /{id}` 和 `PUT /{id}/status`。另外提供：

- `GET /api/farm/greenhouses/list-by-farm/{farmId}`
- `GET /api/farm/plots/list-by-greenhouse/{greenhouseId}`
- `GET /api/farm/crop-batches/list-by-plot/{plotId}`

分页参数统一使用 `pageNum`、`pageSize`。支持 `keyword`、`status`、`farmId`、`greenhouseId`、`plotId` 等模块对应筛选条件。

## Apifox 测试

先登录并将响应中的 Token 配置为请求头：

```http
Authorization: Bearer <token>
```

### 农场

```http
POST http://localhost:8080/api/farm/bases
Content-Type: application/json

{
  "farmName": "寿光番茄示范基地",
  "farmCode": "FARM-SG-001",
  "province": "山东省",
  "city": "潍坊市",
  "district": "寿光市",
  "address": "现代农业产业园 1 号",
  "managerName": "王强",
  "managerPhone": "13800000003",
  "areaMu": 80.5,
  "description": "番茄智慧种植示范基地",
  "status": 1
}
```

分页：`GET /api/farm/bases/page?pageNum=1&pageSize=10&keyword=番茄&status=1`

### 温室

```http
POST http://localhost:8080/api/farm/greenhouses
Content-Type: application/json

{
  "farmId": 1,
  "greenhouseName": "连栋温室 B1",
  "greenhouseCode": "GH-SG-001",
  "greenhouseType": "GLASS",
  "areaMu": 10.5,
  "managerName": "赵敏",
  "status": 1,
  "description": "水肥一体化温室"
}
```

分页：`GET /api/farm/greenhouses/page?pageNum=1&pageSize=10&farmId=1&status=1`

### 地块

```http
POST http://localhost:8080/api/farm/plots
Content-Type: application/json

{
  "farmId": 1,
  "greenhouseId": 1,
  "plotName": "B1 西区",
  "plotCode": "PLOT-SG-001",
  "areaMu": 4.8,
  "soilType": "壤土",
  "irrigationType": "DRIP",
  "status": 1,
  "description": "滴灌番茄地块"
}
```

分页：`GET /api/farm/plots/page?pageNum=1&pageSize=10&farmId=1&greenhouseId=1&status=1`

### 作物批次

```http
POST http://localhost:8080/api/farm/crop-batches
Content-Type: application/json

{
  "farmId": 1,
  "greenhouseId": 1,
  "plotId": 1,
  "cropName": "番茄",
  "variety": "樱桃番茄",
  "batchCode": "TOM-2026-002",
  "plantingDate": "2026-04-10",
  "expectedHarvestDate": "2026-08-20",
  "growthStage": "SEEDLING",
  "status": "PLANNED",
  "description": "2026 年春季批次"
}
```

分页：`GET /api/farm/crop-batches/page?pageNum=1&pageSize=10&plotId=1&status=GROWING`

更新批次状态：

```http
PUT http://localhost:8080/api/farm/crop-batches/1/status
Content-Type: application/json

{"status":"HARVESTED"}
```

## 启动与验证

1. 启动 MySQL 和 Redis。
2. 执行 `02_farm_management.sql`。
3. 在 IDEA 中重新启动 `AgriVisionApplication`。
4. 打开 `http://localhost:8080/doc.html`，可看到农场基地、温室、地块和作物批次四组接口。
5. 重新登录，在 Knife4j 全局鉴权中填写 `Bearer <token>`。
6. 执行 `mvn clean package` 可运行全部集成测试并生成可执行 JAR。

## 已有文件修改

- `MybatisPlusConfig.java`：将 `com.lxy.agrivision.farm.mapper` 加入 Mapper 扫描范围。
- `README.md`：增加农场模块 SQL、目录和文档入口。

其余第一阶段、认证、系统管理和健康检查代码未改变。
