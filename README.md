# 基于微服务与多端协同的小区服务平台

面向智慧社区场景的多端协同服务平台，后端采用 Spring Boot + Spring Cloud Alibaba 微服务架构，分为**居民端（微信小程序）**、**物业端（Web）**、**管理端（Web）** 三端，共用同一套后端服务。

本项目的重点不止于功能实现，而在于验证四件事：

1. 以**领域事件**而非功能模块作为微服务拆分依据，用事件契约保证跨服务最终一致性；
2. **安防告警闭环**在微服务边界下的协作，以及处置状态在多端的一致性；
3. **双通道推送**（WebSocket + 微信小程序订阅消息）的一致性触达；
4. 把技术侧可观测性数据（Actuator 接口耗时、RabbitMQ 消费延迟、状态机时间戳）**转译为治理考核指标**。

---

## 技术栈

| 层次 | 选型 |
|---|---|
| 运行环境 | JDK 17 |
| 后端框架 | Spring Boot 3.2.4、Spring Cloud 2023.0.1、Spring Cloud Alibaba 2023.0.1.0 |
| 注册 / 配置 | Nacos 2.3.2 |
| 网关 | Spring Cloud Gateway |
| 流控熔断 | Sentinel |
| 持久层 | MyBatis-Plus 3.5.7 + MySQL 8 |
| 缓存 / 会话 | Redis 7 |
| 消息 | RabbitMQ 3.13（领域事件） |
| 认证 | JWT（JJWT 0.12.6）+ Refresh Token |
| Web 前端 | Vue 3 + Element Plus + Vite + Pinia + Vue Router + Axios + ECharts |
| 小程序 | 微信小程序原生 |
| 监控日志 | Spring Boot Actuator + ELK |
| 部署 | Docker / Docker Compose |
| 测试 | JUnit、Postman、JMeter |

---

## 系统架构

```mermaid
flowchart TB
    subgraph Client["客户端层"]
        A1["微信小程序（居民）"]
        A2["Vue3 Web（物业端 / 管理端）"]
    end

    subgraph Access["接入层"]
        B["Spring Cloud Gateway :8080<br/>路由 · JWT 鉴权 · 限流 · TraceId"]
    end

    subgraph Service["业务服务层"]
        C1["sc-auth-user :8081"]
        C2["sc-property :8082"]
        C3["sc-community :8083"]
        C4["sc-message :8084"]
        C5["sc-security :8085"]
        C6["sc-statistics :8086"]
    end

    subgraph Infra["基础设施层"]
        D1["Nacos"]
        D2["RabbitMQ"]
        D3["Redis"]
        D4["MySQL"]
        D5["Sentinel"]
    end

    A1 -->|HTTPS / WSS| B
    A2 -->|HTTPS / WSS| B
    B --> C1
    B --> C2
    B --> C3
    B --> C4
    B --> C5
    B --> C6
    C1 -.领域事件.-> D2
    C2 -.领域事件.-> D2
    C4 -.领域事件.-> D2
    C5 -.领域事件.-> D2
    D2 -.消费.-> C4
    D2 -.消费.-> C6
```

### 微服务拆分

| 服务 | 端口 | 数据库 | 职责 | 发布事件 |
|---|---|---|---|---|
| `sc-gateway` | 8080 | — | 路由转发、JWT 统一鉴权、跨域、流控、链路追踪 | — |
| `sc-auth-user` | 8081 | `sc_auth` | 统一认证、用户与角色权限、房屋绑定 | 用户注册 |
| `sc-property` | 8082 | `sc_property` | 缴费、报修工单（含 AI 优先级模块）、公告、投诉建议、资产 | `PAYMENT_COMPLETED`、`WORK_ORDER_DISPATCHED`、`WORK_ORDER_COMPLETED`、`ANNOUNCEMENT_PUBLISHED` |
| `sc-community` | 8083 | `sc_community` | 论坛邻里互动、评论点赞、便民信息、内容审核 | 帖子发布 |
| `sc-message` | 8084 | `sc_message` | WebSocket 与小程序订阅消息双通道、消息中心 | `MESSAGE_CONSUMED` |
| `sc-security` | 8085 | `sc_security` | 告警接收、预案匹配、处置状态机、态势时间线 | `ALARM_TRIGGERED`、`ALARM_STATUS_CHANGED` |
| `sc-statistics` | 8086 | `sc_statistics` | 运营看板、处置时效指标聚合 | — |
| `sc-common` | — | — | 公共库：统一响应、错误码、异常处理、JWT、领域事件契约 | — |

> AI 辅助优先级判定作为 **sc-property 服务内部模块**，不单独建服务，以控制治理复杂度。
> 每个服务使用独立数据库 schema，服务之间不跨库直连，只通过领域事件协作，避免退化为分布式单体。

---

## 目录结构

```
smart community by spring boot/
├── pom.xml                     聚合父 POM（依赖与版本统一管理）
├── sc-common/                  公共基础库
│   └── src/main/java/com/smartcommunity/common/
│       ├── api/                统一响应 Result / 分页 PageResult / 错误码 ErrorCode
│       ├── constant/           请求头与客户端类型常量
│       ├── event/              领域事件信封、事件类型、MQ 拓扑常量
│       ├── exception/          业务异常与全局异常处理
│       ├── security/           JWT 工具、用户上下文、自动装配
│       └── web/                TraceId 与用户上下文过滤器、Web 自动装配
├── sc-gateway/                 API 网关（WebFlux）
├── sc-auth-user/               认证与用户服务
├── sc-property/                物业服务（含 AI 优先级模块）
├── sc-community/               社区互动服务
├── sc-message/                 消息通知服务
├── sc-security/                安防服务
├── sc-statistics/              统计服务
├── deploy/
│   └── docker-compose.yml      MySQL / Redis / RabbitMQ / Nacos / Sentinel
├── sql/
│   └── 01-create-databases.sql 各服务独立数据库初始化
└── Documents/                  开题报告与需求设计文档
```

---

## 环境要求

| 软件 | 版本 |
|---|---|
| JDK | 17 |
| Maven | 3.9+ |
| Node.js | 18+（前端阶段使用） |
| Docker Desktop | 20+（含 Docker Compose v2） |

---

## 快速开始

### 1. 启动基础设施

```powershell
cd deploy
docker compose up -d
```

启动后确认以下端口可用：

| 组件 | 地址 | 说明 |
|---|---|---|
| MySQL | 127.0.0.1:3306 | 账号 `root` / `root123456` |
| Redis | 127.0.0.1:6379 | 无密码 |
| RabbitMQ | 127.0.0.1:5672 | 管理台 http://127.0.0.1:15672 ，账号 `guest` / `guest` |
| Nacos | http://127.0.0.1:8848/nacos | 开发环境未开启鉴权 |
| Sentinel Dashboard | http://127.0.0.1:8858 | 账号 `sentinel` / `sentinel` |

数据库会在 MySQL 容器**首次启动**时自动创建（见 `sql/01-create-databases.sql`）。若改了脚本需要重新初始化，先执行 `docker compose down -v` 再启动。

### 2. 构建

```powershell
# 若 Maven 已加入 PATH
mvn -B -DskipTests package

# 未安装 Maven 时可使用 IntelliJ IDEA 自带 Maven
& "C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.3\plugins\maven\lib\maven3\bin\mvn.cmd" -B -DskipTests package
```

### 3. 启动服务

按依赖顺序启动，建议在 IDE 中直接运行各模块的启动类，或用命令行：

```powershell
java -jar sc-auth-user/target/sc-auth-user-1.0.0-SNAPSHOT.jar
java -jar sc-property/target/sc-property-1.0.0-SNAPSHOT.jar
java -jar sc-community/target/sc-community-1.0.0-SNAPSHOT.jar
java -jar sc-message/target/sc-message-1.0.0-SNAPSHOT.jar
java -jar sc-security/target/sc-security-1.0.0-SNAPSHOT.jar
java -jar sc-statistics/target/sc-statistics-1.0.0-SNAPSHOT.jar
java -jar sc-gateway/target/sc-gateway-1.0.0-SNAPSHOT.jar
```

### 4. 验证

```powershell
# 服务自检（绕过网关，验证服务本身是否正常）
curl http://127.0.0.1:8081/internal/ping

# 网关健康检查
curl http://127.0.0.1:8080/actuator/info

# 未携带令牌访问业务接口，应返回 401 与统一错误结构
curl http://127.0.0.1:8080/api/v1/bills
```

在 Nacos 控制台「服务管理 → 服务列表」中应能看到 7 个服务实例。

---

## 配置说明

所有连接参数都支持环境变量覆盖，本地开发使用默认值即可，无需修改配置文件。

| 环境变量 | 默认值 | 说明 |
|---|---|---|
| `NACOS_ADDR` | `127.0.0.1:8848` | Nacos 地址 |
| `NACOS_NAMESPACE` / `NACOS_GROUP` | `public` / `DEFAULT_GROUP` | 命名空间与分组 |
| `MYSQL_HOST` / `MYSQL_PORT` | `127.0.0.1` / `3306` | MySQL 地址 |
| `MYSQL_USERNAME` / `MYSQL_PASSWORD` | `root` / `root123456` | MySQL 账号 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `127.0.0.1` / `6379` / 空 | Redis 连接 |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` | `127.0.0.1` / `5672` | RabbitMQ 地址 |
| `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | `guest` / `guest` | RabbitMQ 账号 |
| `JWT_SECRET` | 内置开发密钥 | **生产环境必须覆盖**，HS256 要求不少于 32 字节 |
| `SENTINEL_DASHBOARD` | `127.0.0.1:8858` | Sentinel 控制台 |
| `AI_SERVICE_URL` | `http://127.0.0.1:9100` | AI 优先级判定服务 |
| `WECHAT_APP_ID` / `WECHAT_APP_SECRET` | 空 | 小程序订阅消息 |

各服务业务配置项：

| 配置项 | 默认值 | 说明 |
|---|---|---|
| `sc.jwt.access-token-ttl` | `2h` | 访问令牌有效期 |
| `sc.jwt.refresh-token-ttl` | `7d` | 刷新令牌有效期 |
| `sc.property.ai.timeout` | `3s` | AI 调用超时，超时即降级规则引擎 |
| `sc.property.ai.confidence-threshold` | `0.7` | 置信度阈值，低于此值降级 |
| `sc.statistics.aggregate.cron` | `0 */5 * * * ?` | 处置时效指标聚合周期 |
| `sc.gateway.security.whitelist` | 登录等公开接口 | 网关免鉴权路径 |

> 内置账号密码仅用于本地开发，部署到服务器前必须全部替换。

---

## 接口约定

### 统一响应

```json
{
  "code": 0,
  "message": "success",
  "data": {},
  "traceId": "8f3a1c9d2e4b4f6a"
}
```

### 错误码分段

| 区间 | 含义 | 示例 |
|---|---|---|
| `0` | 成功 | `SUCCESS` |
| `1xxx` | 认证与授权 | `1001` 未认证、`1003` Token 过期、`1004` 无权限 |
| `2xxx` | 业务校验 | `2003` 数据不存在、`2004` 状态冲突、`2101` AI 已降级 |
| `3xxx` | 系统与基础设施 | `3001` 系统错误、`3003` 触发限流 |

### 鉴权

- 网关校验 JWT 后向下游透传 `X-User-Id`、`X-User-Role`、`X-Client-Type` 三个请求头；
- 业务服务通过 `UserContextHolder` 获取当前登录人，无需重复解析令牌；
- `refresh` 类型令牌不允许访问业务接口；
- 小程序 WebSocket 握手可通过 `?token=` 传递令牌。

### 领域事件

统一信封，消费端按 `eventId` 去重保证幂等：

```json
{
  "eventId": "3f2a...",
  "eventType": "PAYMENT_COMPLETED",
  "occurredAt": "2027-03-01T10:00:00Z",
  "version": "1.0",
  "payload": { "billId": "1", "userId": "2", "amount": 300.00 }
}
```

交换机 `sc.domain-event`（topic），队列 `sc.message.event.queue` 与 `sc.statistics.event.queue`，各配死信队列。

---

## 核心业务规则

### 工单优先级判定

1. 工单进入「待受理」即触发判定；
2. 硬约束场景（困人、燃气泄漏、跳闸）由规则引擎直接锁定「紧急」，不调用 AI；
3. 其余场景调用 AI，返回 `{priority, confidence}`；
4. 置信度低于 `0.7`、调用超时（3s）或异常，均降级为关键词规则默认值；
5. 物业可手动覆盖优先级，写入操作日志，原判定结果保留可追溯；
6. 类别一致性校验只提示物业复核，**不自动覆盖**居民所选类别；
7. AI 是增强项，完全不可用时报修主流程仍可正常完成。

### 处置时效指标

由统计服务定时聚合，按楼栋与时段下钻：

| 指标 | 计算方式 |
|---|---|
| 告警响应时效 | `first_handle_at - triggered_at` |
| 工单处理时长 | `completed_at - accepted_at`（按优先级分桶） |
| 消息触达延迟 | `message_delivery.consumed_at - event.occurredAt` |

---

## 当前进度

已完成（工程骨架）：

- 9 个 Maven 模块与版本统一管理，`mvn package` 全量通过；
- 公共库：统一响应、错误码、全局异常、JWT、用户上下文、TraceId、领域事件契约与 MQ 拓扑；
- 网关：7 组路由规则、JWT 鉴权过滤器、跨域、链路追踪，独立启动验证通过；
- 六个业务服务启动模块与完整配置（独立 schema、Nacos、Redis、RabbitMQ、Sentinel、Actuator）；
- Docker Compose 基础设施编排与建库脚本。

待完成（对应开题报告技术路线）：

1. 数据库建表 DDL、实体与 Mapper（阶段二）；
2. 认证与缴费、工单等核心业务逻辑（阶段四）；
3. 消息服务双通道推送与本地消息表可靠投递；
4. 安防告警闭环与处置状态机多端同步；
5. 统计服务处置时效指标聚合与看板；
6. Vue3 物业端 / 管理端与微信小程序居民端；
7. 单元测试、接口测试、性能压测与 Sentinel 规则；
8. Docker 镜像构建与 CI/CD 流水线。

---

## 相关文档

- [开题报告](Documents/开题报告.md)
- [需求与设计](Documents/需求与设计.md)
