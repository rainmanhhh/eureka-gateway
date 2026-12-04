---
name: gateway-routing
description: eureka-gateway 路由配置知识（gateway 层级）：Spring Cloud Gateway routes 的两种来源（eureka 自动发现 / 手动挂载）、手动挂载两种惯用写法（大写 M- 开头挂载业务服务、gatewayAdmin 回环暴露网关自身管理接口）、首段大小写与 rule group 的联动规则、StripPrefix 语义与规则表 group 匹配。配置或排查网关路由、新增手动挂载服务、暴露/访问网关管理接口（如 /_captcha/gen|check）、以及涉及 auth.rule 的 group 匹配与 anon/captcha 豁免时使用。
---

# eureka-gateway 路由配置

## 一、路由的两种来源

1. **自动发现**：服务注册到 eureka 后由网关自动发现转发，路径 `/{服务注册名大写}/{path}`，首段解析为 rule group=`服务注册名`（如 `/SMS-SERVER/pub/sendVerifyCode` → group=`SMS-SERVER`）。**只适用于 springboot 架构（能通过 eureka client 注册）的服务**。
2. **手动挂载**：`spring.cloud.gateway.routes` 配置成员（类似 nginx 反向代理）。供**非 springboot 架构服务**（无法自动注册）与**网关自身管理接口**使用。

## 二、手动挂载的两种惯用写法

配置文件：`src/main/resources/application-dev.yml`（本地 dev）；生产在**外部 `config/application-env.yml`**（启动脚本激活 `profile: env`）。路由全部在配置文件中定义，**源码无硬编码**（grep `GatewayAdmin`/`M-` 在 `src/main/kotlin` 无命中）。

### 写法 1：挂载业务服务（非 springboot）——大写 `M-` 开头路径

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: some-service            # 任意 id
          uri: http://127.0.0.1:10000 # 目标服务地址
          predicates:
            - Path=/M-some-path/**    # 惯用 M- 前缀 + 首段大写
          filters:
            - StripPrefix=1
```

- 首段**大写**（如 `M-some-path`）→ 该段被解析为 **rule group**，服务可匹配 `group=M-some-path` 下的规则
- 首段**小写**开头 → 只匹配公共规则（common group，`auth.rule.group=''`）
- `M-` 前缀是惯用约定（starter README 示例写法），无特殊处理逻辑；关键是**首段首字母大写**
- `StripPrefix=1`：转发前去掉第一段（`/M-some-path/foo/bar` → 服务实际收到 `/foo/bar`）

### 写法 2：暴露网关自身管理接口——`gatewayAdmin` 回环路由

```yaml
        - id: gatewayAdmin
          uri: http://127.0.0.1:${server.port}  # 回环到网关自身端口
          predicates:
            - Path=/GatewayAdmin/**
          filters:
            - StripPrefix=1
            - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin Access-Control-Expose-Headers
```

- `/GatewayAdmin/**` 首段大写 → rule group=`GatewayAdmin`
- `uri` 回环到自身端口：网关自己的 controller（如 `/_captcha/gen|check`、管理端点）经此路由进入网关自身鉴权管线
- 外部网络访问管理接口时**必须配置此转发**，否则直接跨域访问会报错（跨域由 `DedupeResponseHeader` 过滤器配合 CORS 配置）
- 典型联动：规则表需配 `group:GatewayAdmin / pattern:/_captcha/** / type:anon` 豁免（否则被公共 `/**` 拦 403）；`type=captcha` 同理按 group 匹配

## 三、与规则表（auth.rule）的联动

- 手动挂载路由的首段大写值 = 规则表 `group` 列取值（`GatewayAdmin`、`M-some-path` 等）
- 自动发现服务：group = eureka 注册名（大写）
- pattern 一律为**剥离路径前缀后**的 AntPath 子路径
- 修改规则（增删 anon/captcha 行）后需触发规则刷新才生效（见根 skill / BASE-DATA /rules 说明）

## 四、排查速记

| 现象 | 排查 |
|---|---|
| 非 springboot 服务调不通 | 未手动挂载 routes；或挂了但规则表缺 group 对应行 |
| `/GatewayAdmin/...` 404/403 | 检查是否配置 gatewayAdmin 路由（回环 + StripPrefix=1）；规则表 `group:GatewayAdmin` 豁免是否还在 |
| 管理接口跨域报错 | 路由是否带 `DedupeResponseHeader` 过滤器 |
| 请求前缀未去掉 | 路由缺 `StripPrefix=1`，服务的 controller 路径与网关路径不一致 |

## 五、相关索引

- 手动挂载写法源头与示例：`../../gateway-server-spring-boot-starter/README.md`（routes 配置段注释）
- 工作区级（高层级）总览与部署地图：根目录 `.agents/skills/microservices-workspace/SKILL.md`、`000services/README.md`