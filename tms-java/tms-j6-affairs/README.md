# tms-j6-affairs 车务管理

车务管理服务，聚合挂车、车辆、司机、车队四块业务。

- 基础包：`com.zeroone.star.affairs`
- 上下文路径：`/affairs`
- 服务名/端口占位：`sn.affairs` / `sp.affairs`

## 一、模块合并说明

本模块是以下来源模块的业务代码归并目标（`tms-j6-ai` 不在迁移范围，仍独立部署）：

| 来源模块 | 迁入内容 |
|---|---|
| `tms-j6-driver` | 司机单个/批量审核、司机银行账号新增与按司机查询 |
| `tms-j6-team` | 车队新增/修改/批量审核、车队命令与查询服务、车队银行卡主子表同步 |
| `tms-j6-trailer` | 挂车分页/详情/导出查询、挂车批量审核/分配/删除、挂车新增/修改/批量修改经营方式 |
| `tms-j6-vehicle` | 车辆批量审核/删除/启停/改负责人、车辆新增/修改/经营方式 |
| `tms-affairs` | 司机新增/修改/删除/经营方式/负责人（本模块原有能力） |

> 5 个来源模块的目录仍完整保留在仓库中（组员继续维护和测试），
> 但默认不参与聚合构建，详见「四、构建与测试」。

## 二、对外接口

Controller 统一放在 `com.zeroone.star.affairs.controller`，业务代码按 `driver`、`team`、
`trailer`、`vehicle` 分包。

| Controller | 请求前缀 | 主要能力 |
|---|---|---|
| `TrailerQueryController` | `/trailer` | 分页、详情、Excel 导出 |
| `TrailerActionController` | `/trailer` | 批量审核、批量分配负责人、批量删除；新增/修改/改经营方式（`@Hidden`，兼容来源模块 `/bracket/action/**` 旧地址） |
| `TrailerModifyController` | `/trailer` | 新增挂车、修改挂车、修改经营方式（对外文档入口） |
| `VehicleQueryController` | `/vehicle` | 分页、详情、导出 |
| `VehicleModifyController` | `/vehicle` | 新增车辆、修改车辆、修改经营方式 |
| `VehicleActionController` | `/vehicle` | 批量审核、启用/禁用、批量改负责人、修改经营方式；另含 `batchDelete`/`batchDisabled`/`batchEnabled`/`manager/update` 旧地址兼容入口（`@Hidden`） |
| `DriverQueryController` | `/driver` | 司机分页、详情 |
| `DriverModifyController` | `/driver` | 新增、修改、批量删除、经营方式、负责人 |
| `DriverFinanceController` | `/driver/bank` | 银行账号新增、按司机查询 |
| `DriverActionController` | `/driver` | 单个/批量审核、启停、经营方式、负责人 |
| `FleetQueryController` | `/team/fleet` | 车队分页、详情 |
| `FleetCommandController` | `/team/fleet` | 批量分配负责人 |
| `TeamModifyController` | `/team` | 车队新增、修改、批量审核 |
| `TeamVehicleBindController` | `/team` | 车队车辆绑定/解绑、车队删除 |
| `TeamDriverBindController` | `/team` | 车队司机绑定/解绑、司机列表 |

### 网关地址映射

来源模块不再作为独立服务部署，网关（`tms-gateway`）把原前缀统一重写到
`tms-j6-affairs`，对外地址保持不变：

| 对外地址（合并前） | 网关重写后 |
|---|---|
| `/team/**` | `/affairs/team/**` |
| `/driver/**` | `/affairs/driver/**` |
| `/vehicle/**` | `/affairs/vehicle/**` |
| `/trailer/**` | `/affairs/trailer/**` |
| `/bracket/**` | `/affairs/trailer/**` |
| `/bracket/action/**` | `/affairs/trailer/**` |

> `tms-j6-ai` 未参与本次合并，`/ai/**` 仍由 AI 服务自行提供，网关不再为其配置路由。

> 合并前 `driver` 模块没有配置上下文路径，`/driver-audit`、`/add-driver-bank` 这类
> 平铺地址也未接入网关；合并时按模块统一的 REST 风格归一为 `/driver/audit`、
> `/driver/bank/add`，旧地址不再提供。

## 三、合并时处理掉的重复与冲突

| 重复/冲突 | 处理方式 |
|---|---|
| `DriverAuditMapper` / `IDriverAuditService` / `DriverAuditServiceImpl` 与 `DriverMapper` / `IDriverService` | 三者映射同一张 `t_driver`，只保留后者，审核逻辑走 `IDriverService` + `DriverAuditConvertMapper` |
| `Trailer`（`t_trailer`）与 `Bracket`（`t_bracket`） | 库中只有 `t_bracket`，统一用 `Bracket` + `BracketMapper`，删除错误的 `Trailer` / `TrailerMapper` |
| `BracketMapper`（查询）与 `TrailerMapper`（操作） | 合并为一个 `BracketMapper`，`existsAssignableManager` 一并迁入 |
| `Vehicle` 与 `TVehicle`（均映射 `t_vehicle`，字段完全相同） | 统一为 `TVehicle`，车队车辆绑定处一并改为 `TVehicle`，删除重复实体 |
| `VehicleMapper` 与 `TVehicleMapper` | 只保留 `TVehicleMapper`，批量操作、新增修改、关联查询都走它 |
| `VehicleController` / `VehicleApis` / `VehicleManageController` 与既有 `VehicleActionController` / `VehicleModifyController` | 能力重合，只迁 Service 与 DTO，控制器沿用既有实现；来源模块的 `batchDelete`/`batchDisabled`/`batchEnabled`/`manager/update` 4 个旧地址以 `@Hidden` 兼容入口保留 |
| `TrailerActionController`（来源）与 `TrailerModifyController`（本模块占位） | 新增/修改/改经营方式逻辑只有一份（`ITrailerService`），前者保留来源模块的 JSON 契约（`/trailer/add-trailer` 等，`@Hidden`），后者以表单参数形式对外（`/trailer/save` 等） |
| `TrailerAddDTO`/`TrailerModifyDTO`/`TrailerVO` 字段与 `t_bracket` 列名 | 字段语义一致但命名不同（如 `trailerPlateNumber`↔`bracketNo`、`vehicleLicenseOriginal`↔`drivingLicensePic`），新增 `trailer.convert.TrailerConvertMapper` 显式声明对应关系 |
| `MsDriverAuditMapper`、`MsDriverBankMapper`、`MsFleetMapper`、`msMapper` | 按模块约定统一为 `driver.convert.*`、`team.convert.FleetConvertMapper`、`vehicle.convert.VehicleConvertMapper` |
| `TeamVehicleComponentInit`、`TeamVehicleMyBatisInit`、各模块 `ComponentInit` / `MyBatisInit` | 合并为模块内唯一的 `config.ComponentInit` / `config.MyBatisInit` |
| `DriverAuditController`、`DriverBankController`、`FleetController`、`TeamDriverController`、`TeamDeleteController`、`VehicleManageController` | 分别并入同域既有控制器，不再保留同名重复控制器 |

顺带修正的缺陷（均已在代码注释中说明）：

- 司机批量审核：源实现用 `saveBatch` 做审核，会插入新行；改为 `updateBatchById`。
- 司机银行账号新增：`bank_id` 是 `INPUT` 策略且表无默认值，补 `IdWorker` 生成主键。
- 车队新增：`t_fleet.fleet_id` 无自增，`Fleet` 主键策略由 `INPUT` 改为 `ASSIGN_ID`。
- 挂车新增：源实现基于错误的 `Trailer`（`t_trailer`）实体，且把 `enterpriseId`/`createUser*`
  留作 TODO，落库后会被企业隔离的列表查询过滤掉；迁移时按 `t_bracket` 写入并补齐主键
  （`IdWorker`）、企业、创建人、审核状态（待审核）、删除标记。
- 挂车修改：源实现修改后保留原审核状态，与本模块接口文档「修改后重新进入待审核」及车辆模块
  行为冲突，按后者统一（重置为待审核）；若业务上不希望重置，去掉
  `TrailerServiceImpl#modifyTrailer` 中的 `setAuditStatus` 一行即可。

## 四、构建与测试

6 个来源模块默认不参与聚合构建（代码已迁入本模块，且其中部分代码自身尚未编译通过），
但目录完整保留。单独构建某个来源模块时显式激活 profile：

```bash
# 目录：tms-java
# 默认构建（只构建公共模块 + tms-j6-affairs）
mvn -o -DskipTests package

# 本模块测试
mvn -o -pl tms-j6-affairs -am test

# 需要继续维护/测试来源模块时
mvn -o -P j6-source-modules -pl tms-j6-team -am test
```

## 五、已知待实现

- 挂车「新增/修改」只覆盖接口 DTO 声明的字段；`t_bracket` 中的发证机关、行驶证附件、
  所属人性质等列暂无接口入参，保持为空（与源实现一致）。
- 挂车批量审核/分配/删除沿用源实现，未做企业隔离过滤（按主键 + 未删除条件更新）。

## 六、配置说明

- `JacksonInit`：由 `tms-j6-vehicle` 迁入，全局统一 `LocalDateTime` 出入参格式为
  `yyyy-MM-dd HH:mm:ss`（入参额外兼容 ISO 的 `yyyy-MM-ddTHH:mm:ss`），
  与 `tms-common` 声明的 `spring.jackson.date-format` 保持一致。
- `application.yaml`：只保留服务基础配置。`tms-j6-ai` 不在迁移范围，曾遗留的 DashScope、
  MCP 客户端与 MCP Nacos 配置（以及 pom 中对应的 spring-ai 依赖）已一并清理，
  避免没有对应代码却触发 AI 自动装配导致启动失败。
- `Dockerfile`：镜像内 jar 名修正为 `tms-j6-affairs-1.0.0-SNAPSHOT.jar`。

## 七、启动注意事项

- JDK 17 在中文 Windows 上默认字符集为 GBK，`tms-common` 通过 `spring.config.import` 拉取的
  Nacos 配置含中文注释时会被 SCA（spring-cloud-alibaba）按 UTF-8 解析而失败，异常被吞成
  “Config data resource ... does not exist”，表现为所有服务启动即失败。
  启动参数需加 `-Dfile.encoding=UTF-8`，或直接用 JDK 18+（默认 UTF-8）运行。
- 本地需先启动 Nacos（`tms-dev` 命名空间）与 MySQL，`data-source.yaml` / `system.yaml` 缺失同样会导致启动失败。
