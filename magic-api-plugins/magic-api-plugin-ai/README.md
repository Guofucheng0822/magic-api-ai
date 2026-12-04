# magic-api-plugin-ai

在 Magic-API 控制台里用对话查询已接入的数据库，并把确认过的查询保存成接口。

完整改动见仓库根目录 [docs/本仓库改动说明.md](../../docs/本仓库改动说明.md)。二次开发步骤见 [docs/使用指南.md](../../docs/使用指南.md)。内置 AI Skills（名称、匹配关键词、如何新增）见 [docs/AI技能目录.md](../../docs/AI技能目录.md)。

## 引入

```xml
<dependency>
    <groupId>org.ssssssss</groupId>
    <artifactId>magic-api-plugin-ai</artifactId>
    <version>2.2.2</version>
</dependency>
```

需要同时引入 `magic-api-spring-boot-starter`，并开启 `magic-api.web`。ClickHouse、Redis、Doris、SelectDB 按项目需要另加对应插件。

## 配置

密钥放在环境变量或业务工程配置里，不要写进本仓库。属性名是 **`enabled` / `api-url`**（不是 `enable` / `base-url`）。**默认推荐通义千问（DashScope / Qwen）**，与根 README、使用指南、示例宿主一致。

### 单提供商（推荐：DashScope / 通义千问）

```yaml
magic-api:
  web: /magic/web
  ai:
    enabled: true
    provider: dashscope
    api-url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
    api-key: ${MAGIC_API_AI_API_KEY:}
    model: qwen-plus
    connect-timeout-ms: 5000
    read-timeout-ms: 60000
    # 可选：/ai/create 与 /ai/crud/publish 成功后锁定「AI生成」分组（默认 false）
    lock-after-publish: false
    # 可选：服务端会话存储（默认 false；开启后 /ai/sessions* 可用，控制台仍保留 localStorage 兜底）
    session-store:
      enabled: false
      max-sessions: 30
      directory: .magic-ai-sessions
    rate-limit:
      enabled: true
      capacity: 20
      refill-tokens: 20
      refill-period-ms: 60000
```

也可使用兼容模式 URL（`.../compatible-mode/v1/chat/completions`）；流式对话会按配置的 `api-url` 推导。

`lock-after-publish: true` 时，保存/发布成功后会调用分组级联锁（与控制台「锁定分组」相同），冻结「AI生成」分组下接口，避免误改；CRUD 批量发布在整批结束后只锁一次。响应里带 `groupLocked`。

### 多提供商（`providers` 完整样例）

配置了 `providers` 后以 map 为准；用 `active-provider` / `active-model` 指定默认选择：

```yaml
magic-api:
  web: /magic/web
  ai:
    enabled: true
    active-provider: dashscope
    active-model: qwen-plus
    connect-timeout-ms: 5000
    read-timeout-ms: 60000
    rate-limit:
      enabled: true
      capacity: 20
      refill-tokens: 20
      refill-period-ms: 60000
    providers:
      dashscope:
        label: 通义千问
        api-url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
        api-key: ${MAGIC_API_AI_API_KEY:}
        model: qwen-plus
        models:
          - qwen-plus
          - qwen-turbo
          - qwen-max
      deepseek:
        label: DeepSeek
        api-url: https://api.deepseek.com/chat/completions
        api-key: ${MAGIC_API_AI_DEEPSEEK_API_KEY:}
        model: deepseek-chat
        models:
          - deepseek-chat
          - deepseek-reasoner
      openai:
        label: OpenAI
        api-url: https://api.openai.com/v1/chat/completions
        api-key: ${MAGIC_API_AI_OPENAI_API_KEY:}
        model: gpt-4o-mini
        models:
          - gpt-4o-mini
          - gpt-4o
```

`providers` 的 key 还可以是 `claude`、`zhipu`、`minimax`。

### 附录：单提供商 DeepSeek

```yaml
magic-api:
  ai:
    enabled: true
    provider: deepseek
    api-url: https://api.deepseek.com/chat/completions
    api-key: ${MAGIC_API_AI_API_KEY:}
    model: deepseek-chat
```

`GET /ai/status` 返回 `enabled`、`provider`、`model`、`apiKeyConfigured`（布尔，不回传密钥）等运维字段，并附带已注册数据源的安全摘要：`datasources[]`（`key` / `name` / `reachable` / `poolType` / 可选 `pool` 计数）、`datasourcesHealthy`、`reconnectGuidance`，以及 `sessionStoreEnabled` / `sessionStoreMaxSessions`。**不会**回传密码、用户名或 JDBC URL；错误信息会脱敏。未配置提供商时 chat 接口返回 HTTP 400；chat/query 超限返回 HTTP 429。

### 可选：服务端 AI 会话存储

默认关闭（安全升级）。开启后，对话历史按登录用户写入 Magic API workspace（文件或 DatabaseResource 均可）下的 `{directory}/{owner}/{id}.json`，仅存与控制台 localStorage 相同的 `role` / `content`（不含额外密钥）。接口：

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `{web}/ai/sessions` | 列出当前用户会话 |
| PUT | `{web}/ai/sessions` | 全量同步 `{ "sessions": [...] }` |
| POST | `{web}/ai/sessions` | 创建/更新单条 |
| GET / DELETE | `{web}/ai/sessions/{id}` | 读取 / 删除 |

未开启时上述接口返回 400；控制台继续只用 `localStorage`。

### 长闲置断连（upstream #114）与连接池校验

演示环境或长驻进程在数据库 `wait_timeout` / kill session 后，连接池里可能残留失效连接，AI 查询会间歇失败。请在宿主数据源开启「借出前校验」（与通义千问 / DashScope 联调无关，是 JDBC 池配置）：

```yaml
# HikariCP（Spring Boot 2.7 默认）
spring:
  datasource:
    hikari:
      connection-test-query: SELECT 1
      max-lifetime: 1700000   # 建议小于 DB wait_timeout
      keepalive-time: 300000  # 可选：空闲保活

# 若使用 Druid
spring:
  datasource:
    druid:
      test-on-borrow: true
      validation-query: SELECT 1
      test-while-idle: true
```

排障：先 `GET {web}/ai/status`，看 `datasources[].reachable` 与 `datasourcesHealthy`；若为 false，按上面启用校验并确认数据库存活后再用千问（如 `qwen-plus`）发起查询。

### 远程推送（环境晋升）

AI 面板在「新建接口 → 在线试调」后可打开「推送到远端」。配置读取 `GET {web}/ai/push/config`（需 `PUSH` 权限，不回传密钥），实际推送仍走工作台 `POST {web}/push`，并受 `magic-api.push.*` SSRF 白名单约束：

```yaml
magic-api:
  secret-key: "change-me-on-remote"   # 远端校验用；本机出站也要填这个值
  push-path: /_magic-api-sync
  push:
    https-only: true
    allowed-hosts:
      - staging.example.com
    allow-private-targets: false
```

`allowed-hosts` 为空时出站推送禁用，面板会显示明确提示；目标主机不在列表中时前后端都会拒绝。

### Schema 注入（表白名单 / Redis key 采样）

默认把已加载库的表字段注入 AI 提示词。生产环境建议收紧：

```yaml
magic-api:
  ai:
    schema:
      # 非空时只保留这些表（大小写不敏感、精确表名）
      include-tables:
        - orders
        - order_item
      # 始终排除（在 include 之后再过滤）
      exclude-tables:
        - audit_log
        - sys_config
      # 是否 SCAN 采样 Redis key 进 schema/提示词；默认 false（更安全）
      redis-key-sample: false
      # 开启采样时最多采多少个 key
      redis-key-sample-limit: 20
```

### Doris / SelectDB TLS

Doris、SelectDB 插件在 JDBC URL **未**显式写 `useSSL=` 时，默认拼 `useSSL=true`。本地明文协议可显式关闭，或在 `address` 里自己写 `useSSL=false`：

```yaml
doris:
  address: 127.0.0.1:9030
  username: root
  password: ""
  db: demo
  use-ssl: false   # 默认 true；也可用 address 查询串覆盖

selectdb:
  address: 127.0.0.1:9030
  use-ssl: true
```

## 使用

1. 打开 Magic 控制台，用 `Ctrl+Shift+A` 或数据源里的 AI 入口打开对话。
2. 用业务说法描述要查的数据。助手按已加载的库表生成只读脚本并执行。
3. 查询结果可以导出 CSV。回复内容是接口文档时，可以导出 Markdown。
4. 需要留成接口时，在面板里填写名称、路径、方法和参数后保存。保存的是新接口，不覆盖当前打开的接口。
5. 在数据源表结构中点选一张表后，可「生成 CRUD 草稿」：按 schema 确定性生成 list/get/create/update（可选 delete）脚本，**默认不发布**。可预览、下载 `.ms` zip（给 Cursor/IDE），或确认后保存（需 `SAVE`）。

会话历史保存在当前浏览器，换浏览器或清除站点数据后不再保留。

## Schema → CRUD 草稿

| 接口 | 说明 |
|---|---|
| `POST /ai/crud/draft` | 根据 `/ai/schema` 生成可审查草稿（JSON）。body：`datasource`、`tables`、`includeDelete` |
| `POST /ai/crud/download` | 同上入参，返回 `magic-crud-drafts.zip`（每表目录下 `.ms`） |
| `POST /ai/crud/publish` | 可选：发布选中的 `drafts`（走现有 `ApiCreateService` / 溯源标记；若 `lock-after-publish=true` 则批末锁定目标分组） |

生成不调用大模型（模板基于 skill-db 约定）；对话仍可优先使用 DashScope/Qwen。

## API 目录导出 / AI Context Pack（upstream #127）

批量导出全部（或按分组过滤）接口文档，供前端分享与 LLM / Cursor 上下文，不再限于对话里单条 Markdown。

| 接口 | 说明 |
|---|---|
| `POST /ai/catalog` | 预览 JSON：`markdown` + `openapi`（Swagger 2.0）+ `context`（紧凑 LLM 文本） |
| `POST /ai/catalog/markdown` | 下载 `magic-api-catalog.md` |
| `POST /ai/catalog/openapi` | 下载 `magic-api-openapi.json`（与 swagger/springdoc 同形） |
| `POST /ai/catalog/context-pack` | 下载 zip：`README.md` + `catalog.md` + `context.md` + `openapi.json` |

可选 body：`groups` / `groupIds`、`title`、`prefix`、`basePath`、`includeExamples`。控制台 AI 面板标题栏「导出目录」一键下载 context pack。

## 权限与只读沙箱

AI 端点在登录之外还会校验控制台权限（与 Magic 资源权限一致）：

| 接口 | 权限 |
|---|---|
| `/ai/schema`、`/ai/query`、`/ai/crud/draft`、`/ai/catalog` | `VIEW` |
| `/ai/export`、`/ai/crud/download`、`/ai/catalog/markdown`、`/ai/catalog/openapi`、`/ai/catalog/context-pack` | `DOWNLOAD` |
| `/ai/create`、`/ai/crud/publish` | `SAVE`（且不允许只读模式） |

`/ai/query` 与 `/ai/export` 只执行只读脚本：须包含 `select*` / Redis 只读调用；禁止写入 SQL/`db.update` 等；并拒绝 `import`、反射、`Runtime`/`ProcessBuilder` 等危险互操作。
