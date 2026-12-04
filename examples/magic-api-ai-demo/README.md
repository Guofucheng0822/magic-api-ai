# magic-api-ai-demo

Spring Boot **2.7** host that wires `magic-api-spring-boot-starter` + `magic-api-plugin-ai` against embedded **H2** (optional Docker MySQL). Default documented AI provider is **DashScope / Qwen**.

## Prerequisites

- JDK 17–21
- Maven 3.6.3+
- (AI chat) DashScope API key from [阿里云百炼](https://bailian.console.aliyun.com/)

## One-command start (H2 + Qwen)

From the **repository root**:

```bash
export MAGIC_API_AI_API_KEY=sk-xxxxxxxx

mvn -pl examples/magic-api-ai-demo -am spring-boot:run \
  -Dskip.npm=true \
  -Dspring-boot.run.profiles=dashscope
```

Then open:

| URL | Purpose |
|-----|---------|
| http://localhost:9999/magic/web | Magic-API console (`Ctrl+Shift+A` for AI) |
| http://localhost:9999/magic/web/ai/status | AI plugin status (no key echoed) |
| http://localhost:9999/h2-console | H2 console (JDBC URL from `application.yml`) |

Sample tables: `demo_user`, `demo_order` (seeded for schema / query demos).

### Console only (no AI key)

```bash
mvn -pl examples/magic-api-ai-demo -am spring-boot:run -Dskip.npm=true
```

AI stays off until the `dashscope` profile is active.

## Optional MySQL

```bash
docker compose -f examples/magic-api-ai-demo/docker-compose.yml up -d

export MAGIC_API_AI_API_KEY=sk-xxxxxxxx

mvn -pl examples/magic-api-ai-demo -am spring-boot:run \
  -Dskip.npm=true \
  -Dspring-boot.run.profiles=mysql,dashscope
```

## Verify

```bash
# Status (dashscope profile; apiKeyConfigured depends on env)
curl -s http://localhost:9999/magic/web/ai/status

# Schema (login not required in this demo)
curl -s http://localhost:9999/magic/web/ai/schema
```

Expect `enabled=true`, `provider=dashscope`, `model=qwen-plus` when the profile is on and the key is set.

## Build notes

- This module is part of the reactor (`examples` → `magic-api-ai-demo`). Prefer building from the repo root so sibling artifacts resolve without a prior `mvn install`.
- `-Dskip.npm=true` skips rebuilding AI / task / component console bundles; committed plugin assets are enough for the demo.
- `spring-boot-starter-data-redis` is on the classpath because the AI plugin references `RedisTemplate` at class load; Redis auto-config is excluded so no Redis server is required.
- If you build the demo **alone** (outside the reactor), install parent artifacts first:

  ```bash
  mvn -DskipTests -Dskip.npm=true clean install
  cd examples/magic-api-ai-demo
  mvn spring-boot:run -Dspring-boot.run.profiles=dashscope
  ```

- Packaged jar:

  ```bash
  mvn -pl examples/magic-api-ai-demo -am package -Dskip.npm=true -DskipTests
  java -jar examples/magic-api-ai-demo/target/magic-api-ai-demo-2.2.2.jar --spring.profiles.active=dashscope
  ```

## Configuration map

| File | Role |
|------|------|
| `application.yml` | Port 9999, H2, magic-api web/resource |
| `application-dashscope.yml` | `magic-api.ai.*` for DashScope / Qwen |
| `application-mysql.yml` | MySQL datasource + schema |

Do **not** commit API keys. Always inject via `MAGIC_API_AI_API_KEY`.

## Security notes (local demo)

This demo intentionally leaves `magic-api.security.username` / `password` empty and sets `magic-api.security.allow-anonymous: true` so the console and AI create/save path work without a login wall.

**Do not copy that into production.** Defaults are fail-closed:

| Knob | Default | Effect |
|------|---------|--------|
| `magic-api.security.username` + `password` | unset | When both unset and `allow-anonymous=false`, SAVE / DELETE / PUSH / UPLOAD (and `/datasource/jdbc/test`) are refused |
| `magic-api.security.allow-anonymous` | `false` | Explicit opt-in for anonymous mutations (demo only) |
| `magic-api.push.allowed-hosts` | `[]` | Empty allowlist disables outbound `/push` (AI panel shows the same); HTTPS-only by default. List hosts to enable AI「推送到远端」 |
| JDBC test drivers | built-in allowlist | Arbitrary `Class.forName` is rejected; extend via `magic-api.security.allowed-jdbc-drivers` |

Upstream references: [#138](https://github.com/ssssssss-team/magic-api/issues/138), [#139](https://github.com/ssssssss-team/magic-api/issues/139), [#140](https://github.com/ssssssss-team/magic-api/issues/140).
