# magic-api-plugin-mcp

将已配置的 Magic HTTP API 暴露为 [MCP（Model Context Protocol）](https://modelcontextprotocol.io/) tools，供 Cursor / Claude Desktop 等智能体调用。对应上游诉求 [#131](https://github.com/ssssssss-team/magic-api/issues/131)。

> **MVP 范围：** SSE 传输 + 同步 JSON-RPC、`tools/list` / `tools/call`、Bearer 鉴权、路径白名单（fail-closed）。完整 Streamable HTTP、resources/prompts、stdio 进程模式见文末「后续扩展」。

## 引入

```xml
<dependency>
    <groupId>org.ssssssss</groupId>
    <artifactId>magic-api-plugin-mcp</artifactId>
    <version>2.2.2</version>
</dependency>
```

需同时引入 `magic-api-spring-boot-starter`。本插件默认**关闭**，需显式 `enabled: true`。

## 配置（中文说明）

前缀：`magic-api.mcp.*`

| 属性 | 默认值 | 说明 |
|------|--------|------|
| `enabled` | `false` | 是否启用 MCP Server |
| `base-path` | `/magic/mcp` | HTTP 基路径 |
| `auth-token` | _空_ | 共享密钥；请求头 `Authorization: Bearer <token>` 或 `X-Magic-Mcp-Token` |
| `allow-anonymous` | `false` | 是否允许无 token；生产请保持 `false` |
| `path-allowlist` | `[]` | 允许暴露的路径 Ant 模式（相对 Magic API 前缀之后）。**空 = 不暴露任何工具** |
| `method-allowlist` | `[]` | 允许的 HTTP 方法（如 `GET`）。空 = 不限制方法 |
| `max-tools` | `100` | `tools/list` 上限 |
| `server-name` | `magic-api` | MCP `serverInfo.name` |
| `server-version` | `2.2.2` | MCP `serverInfo.version` |
| `protocol-version` | `2024-11-05` | 声明的协议版本 |
| `sse-timeout-ms` | `0` | SSE 超时毫秒；`0` 表示不超时 |

### 推荐样例

```yaml
magic-api:
  # Magic 接口前缀（与现有配置一致）
  prefix: /magic/api
  mcp:
    enabled: true
    base-path: /magic/mcp
    auth-token: ${MAGIC_API_MCP_TOKEN:}
    allow-anonymous: false
    # 只暴露演示与只读查询类接口；空列表 = 零工具
    path-allowlist:
      - /demo/**
      - /query/**
    method-allowlist:
      - GET
      - POST
    max-tools: 50
```

**安全默认：**

1. 插件关闭，直到 `enabled=true`
2. 默认拒绝匿名；未配置 `auth-token` 时所有请求 401
3. `path-allowlist` 为空时 `tools/list` 返回空数组（不会把全部 API 暴露给智能体）

## 端点

| 方法 | 路径 | 用途 |
|------|------|------|
| `POST` | `{base-path}` | 同步 JSON-RPC（适合冒烟测试与简单客户端） |
| `GET` | `{base-path}/sse` | MCP SSE：连接后下发 `endpoint` 事件 |
| `POST` | `{base-path}/message?sessionId=` | SSE 消息入口；有会话时经 SSE `message` 回写 |

### 同步调用示例

```bash
# initialize
curl -s -X POST http://localhost:8080/magic/mcp \
  -H "Authorization: Bearer $MAGIC_API_MCP_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":1,"method":"initialize","params":{"protocolVersion":"2024-11-05","capabilities":{},"clientInfo":{"name":"curl","version":"0"}}}'

# tools/list
curl -s -X POST http://localhost:8080/magic/mcp \
  -H "Authorization: Bearer $MAGIC_API_MCP_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":2,"method":"tools/list"}'

# tools/call
curl -s -X POST http://localhost:8080/magic/mcp \
  -H "Authorization: Bearer $MAGIC_API_MCP_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc":"2.0","id":3,"method":"tools/call","params":{"name":"get_demo_echo","arguments":{"q":"hi"}}}'
```

工具名由 `方法_路径` 规范化生成（如 `GET /demo/echo` → `get_demo_echo`）。调用时通过 `MagicAPIService.execute` 执行对应脚本；`arguments` 中的字段进入脚本上下文，`body` / `headers` 分别映射为 `body` / `header`。

### Cursor / Claude Desktop（SSE）

将 MCP 客户端指向宿主的 SSE URL，例如：

```text
http://localhost:8080/magic/mcp/sse
```

并配置与 `auth-token` 一致的 Bearer。具体客户端字段名以各产品文档为准。

## 后续扩展（本 PR 未做）

- Streamable HTTP（新版 MCP 传输）完整会话与恢复
- `resources/*`、`prompts/*`、sampling
- 独立 stdio 进程包装（适合桌面侧本地拉起）
- 按分组 / 标签细粒度 ACL、调用审计日志、限流
- 与官方 MCP Java SDK 对齐（当前为轻量自研 JSON-RPC 子集，减少 Boot 2.7 依赖冲突）

## 测试

```bash
mvn -B -pl magic-api-plugins/magic-api-plugin-mcp -am test
```
