# 智运运输管理系统（TMS）

面向物流企业的 SaaS 运输管理系统，包含车务管理（司机、车辆、车队、挂车）、统一认证鉴权与 AI 智能助手等功能，基于 Spring Cloud 微服务架构，帮助物流企业统一管理运输资源、提升协作效率。

> 团队实训项目，各文件 `@author` 保留原作者署名。本人负责 **AI 智能助手模块（tms-j6-ai）** 与 **司机查询三接口（列表 / 详情 / 导出）**。

## 技术架构

Spring Boot · Spring Cloud Gateway · Nacos · OAuth2 · JWT · MyBatis-Plus · MySQL · Redis · Spring AI Alibaba · MCP · EasyExcel

## 模块结构

| 模块 | 说明 |
|---|---|
| tms-gateway | 网关：动态路由、统一入口 |
| tms-oauth2 / tms-login | 统一认证鉴权：OAuth2 签发 JWT、Redis 存储、令牌注销 |
| tms-j6-affairs | 车务管理：司机、车辆、车队、挂车的查询与维护 |
| tms-j6-ai | AI 智能助手：多智能体路由（LlmRoutingAgent + ReactAgent）、MCP 工具聚合、DashScope 大模型接入 |
| tms-mcp-gateway | MCP 工具网关：聚合下游服务发布的 MCP Server 工具 |
| tms-common | 公共组件：用户上下文、Excel、短信、Redis 等 |
| tms-domain | DTO / VO / Query 定义 |
| tms-apis | 模块间契约接口定义 |

## 核心功能

1. **多智能体路由**：LlmRoutingAgent 识别用户意图后委派通用问答、数据管理双 ReactAgent 协作，路由失败自动降级保障可用
2. **司机查询**：LambdaQueryWrapper 实现 13 项动态筛选与企业隔离，嵌套条件组防 OR 越权；批量 IN + Map 组装将 N+1 的 SQL 由 1+2N 降为固定 3 次
3. **Excel 导出**：EasyExcel 注解式 11 列文件流导出，RFC 5987 中文文件名，先缓冲后输出保证失败返回 JSON 错误

## 运行要求

- JDK 17、Maven 3.9+
- Nacos 3.x（命名空间 `tms-dev`，数据源等配置存放于 Nacos 配置中心）
- MySQL、Redis
- AI 模块需设置环境变量 `AI_DASHSCOPE_API_KEY`（阿里云百炼 API Key，勿写入代码）

```bash
cd tms-java
mvn install -DskipTests
```

注：`tms-j6-ai` 不在父工程默认聚合中，需先在父工程安装依赖后单独构建该模块。

## 验收材料

AI 模块独立跑通的录屏、接口截图、请求/响应报文与 Swagger 文档见：
**https://github.com/2327223402/tms-ai-evidence**

## License

Apache License 2.0
