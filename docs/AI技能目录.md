# AI Skills 目录

面向二次开发与 Cursor / IDE 使用者：说明 `magic-api-plugin-ai` **已内置**的 Skill 提示词——名称、何时匹配、如何扩展。本页只收录仓库里真实存在的 skill 文件，不虚构能力。

| 项 | 位置 |
|----|------|
| 加载与匹配 | [`SkillPromptLoader.java`](../magic-api-plugins/magic-api-plugin-ai/src/main/java/org/ssssssss/magicapi/ai/service/SkillPromptLoader.java) |
| 提示词文件 | [`prompt/*.txt`](../magic-api-plugins/magic-api-plugin-ai/src/main/resources/prompt/) |
| 单测 | [`SkillPromptLoaderTest.java`](../magic-api-plugins/magic-api-plugin-ai/src/test/java/org/ssssssss/magicapi/ai/service/SkillPromptLoaderTest.java) |

上游社区曾有「求 skills」诉求（[ssssssss-team/magic-api#136](https://github.com/ssssssss-team/magic-api/issues/136)）；本 fork 已在控制台 AI 对话路径通过关键词动态注入下列 skills。

---

## 工作原理

每次用户在控制台 AI 对话（或 `/ai/chat`）发消息时，`SkillPromptLoader.buildPrompt(userMessage)` 会组装系统提示词：

1. **始终**加载 `base-prompt.txt`（magic-script 语法、请求参数约定等通用约束）。
2. 按用户消息做**关键词命中计数**，选出命中最多的最多 **3** 个 skill（`MAX_SKILLS = 3`），把对应 `skill-*.txt` 追加进提示词。
3. 再追加「当前环境」约束（主库 / 命名数据源 / ClickHouse / Redis 只读等）以及已加载的**真实表结构**（`DatasourceSchemaService`）。

匹配规则摘要：

- 消息为空或无任何关键词命中时，默认加载：`skill-db-sql` + `skill-request-response`。
- 关键词在 `SKILL_KEYWORDS` 中配置；匹配时对消息做 `toLowerCase()` 后做子串包含判断。
- 同一条消息最多注入 3 个 skill，避免提示词过长。

---

## 内置 Skills 一览

| Skill ID | 源文件 | 用途（摘要） | 典型触发词（节选） |
|----------|--------|--------------|-------------------|
| `skill-db-sql` | `skill-db-sql.txt` | `db.select` / `update` / 分页等手写 SQL | 查询、select、分页、page、新增、insert、修改、update、删除、delete、SQL、数据库… |
| `skill-db-table` | `skill-db-table.txt` | `db.table()` Fluent API（eq/like/page/save…） | table、表、eq、like、orderBy、db.table、链式、fluent、batchInsert… |
| `skill-dynamic-sql` | `skill-dynamic-sql.txt` | MyBatis 风格动态 SQL（`<if>` / `<where>` / `<foreach>`） | 动态、dynamic、条件查询、模糊、搜索、`<if`、`<foreach`… |
| `skill-transaction-cache` | `skill-transaction-cache.txt` | 事务、SQL 缓存、多数据源切换 | 事务、transaction、缓存、cache、多数据源、slave、从库… |
| `skill-request-response` | `skill-request-response.txt` | 请求参数 / header / body / 文件 / 响应 / 校验 | 请求、参数、header、body、上传、下载、response、exit、校验、CRUD… |
| `skill-http-client` | `skill-http-client.txt` | `import http` 调用外部 HTTP API | http、第三方、远程、外部接口、对接、API… |
| `skill-collection-ops` | `skill-collection-ops.txt` | List/Map 链式操作（map/filter/group/tree…） | 集合、数组、filter、group、sort、聚合、树、去重… |
| `skill-linq` | `skill-linq.txt` | 内存 LINQ（`select … from list`） | linq、LINQ、关联查询、内存查询、left join、group by… |
| `skill-java-interop` | `skill-java-interop.txt` | 导入 Java 类 / Spring Bean、类型转换 | java、import、Spring、Bean、::int、asString、自定义函数… |
| `skill-advanced` | `skill-advanced.txt` | 异步、lambda、可选链、日志、env、Redis 查询等进阶写法 | 异步、async、lambda、可选链、log、env、redis、try、catch… |

另有始终加载的底座：

| 文件 | 作用 |
|------|------|
| `base-prompt.txt` | 角色设定、magic-script 核心语法、请求参数注入规则等；**不参与** skill 关键词竞选 |

完整关键词列表以 `SkillPromptLoader` 的 `SKILL_KEYWORDS` 为准；上表仅为便于扫读的节选。

---

## 各 Skill 何时会用到

### `skill-db-sql`（默认之一）

手写 SQL 读写：`db.select` / `selectOne` / `page` / `update` / `insert`，以及 `#{param}` 预编译约定。用户说「查列表」「分页」「增删改」时几乎总会命中。

### `skill-db-table`

用户明确要链式表 API（`db.table('user').where().eq(...).page()`）或提到 `fluent` / `batchInsert` 等时优先。

### `skill-dynamic-sql`

需要可选条件、模糊搜索、MyBatis 标签拼 SQL 时匹配。

### `skill-transaction-cache`

提到事务提交/回滚、SQL 缓存、从库 / 多数据源时匹配。

### `skill-request-response`（默认之一）

写完整 HTTP 接口时常见：取 path/query/body/header、文件上传下载、`exit`、参数校验、CRUD 壳子。

### `skill-http-client`

需要 `http.connect(...).get()/post()` 调第三方时匹配。

### `skill-collection-ops`

对已查出的 List/Map 做 map/filter/分组/树形转换时匹配。

### `skill-linq`

用类 SQL 的 `select … from list` 做内存关联 / 聚合时匹配。

### `skill-java-interop`

需要 `import 'java…'`、Spring Bean、`::int` / `asString` 等互操作时匹配。

### `skill-advanced`

异步块、lambda、可选链、日志、环境变量、Redis 只读命令、try/catch 等。

---

## 如何新增 Skill

代码改动集中在插件模块，无需改控制台前端。

1. **新增提示词文件**  
   在 `magic-api-plugins/magic-api-plugin-ai/src/main/resources/prompt/` 下新增 `skill-<name>.txt`。内容用 Markdown 小节描述 API 与示例脚本（参考现有文件风格）。

2. **注册关键词**  
   在 `SkillPromptLoader` 的 static 块中：

   ```java
   SKILL_KEYWORDS.put("skill-<name>", Arrays.asList(
           "关键词1", "keyword2", /* … */
   ));
   ```

   `loadAllPrompts()` 会按 `SKILL_KEYWORDS` 的 key 自动加载同名 `.txt`，无需另写加载逻辑。

3. **补单测**  
   在 `SkillPromptLoaderTest` 中加一条「含某关键词 → 命中该 skill」的断言；必要时更新 golden prompt 相关测试。

4. **更新本目录**  
   在上方「一览」表与「何时会用到」中补一行，保持文档与代码一致。

5. **注意**  
   - 仍受 `MAX_SKILLS = 3` 限制：关键词过泛会挤掉其它 skill，宜选区分度高的词。  
   - 文件名（不含扩展名）必须与 `SKILL_KEYWORDS` 的 key 一致。  
   - `/ai/query` 只读沙箱与 skill 文案无关：即使 skill 示例含写入，在线查询路径仍会拒绝危险脚本。

---

## Cursor / IDE 规则片段（可复制）

控制台 AI 会自动注入 schema；在 **Cursor** 等 IDE 里本地生成 `.ms` 脚本时，请先拉取表结构再写提示，避免编造字段。

把下面保存为项目规则（例如 `.cursor/rules/magic-api-ai.mdc`），或粘贴进 Cursor User Rules：

```markdown
# magic-api-ai（本 fork）脚本约定

- 目标语法是 magic-script，不是浏览器 JavaScript：用 `var` 与 `for (item in list)`；不要写 `let`/`const`/`===`/箭头函数/`for (var i = 0; …)`（控制台在线生成路径会再约束一轮）。
- SQL 比较符直接写 `>=` `<=` `>` `<`，不要写成 HTML 转义。
- 主库：`db.select` / `db.selectOne` / `db.page`；命名数据源：`db.{key}.select`。ClickHouse：`db.clickhouse.select`（表名大小写敏感）。
- Redis 只读：`redis.get` / `hget` / `hgetall` / `lrange` / `smembers` / `zrange` / `exists` / `ttl` / `scan` 等；不要生成 `set`/`del`/`flush`。
- 参数绑定：SQL 里用 `#{var}`（预编译）；先在作用域定义变量，不要给 `db.select` 传第二参数 map。
- **表结构以运行时为准**：向已登录控制台请求 `GET {magic-api.web}/ai/schema`（需 `VIEW`），把返回的库/表/字段贴进对话；只使用列出的字段，不要编造列名。
- 内置 skill 能力与匹配说明见仓库 `docs/AI技能目录.md`；源文件在 `magic-api-plugins/magic-api-plugin-ai/src/main/resources/prompt/`。
```

拉取 schema 示例（将 `{web}` 换成实际 `magic-api.web`，如 `/magic/web`；需已登录且具备查看权限）：

```bash
curl -s "http://localhost:9999/magic/web/ai/schema" \
  -H "Cookie: /* 控制台登录 Cookie */"
```

更完整的宿主接入与验证步骤见 [使用指南.md](使用指南.md)；插件配置见 [`magic-api-plugin-ai/README.md`](../magic-api-plugins/magic-api-plugin-ai/README.md)。

---

## 相关链接

- 插件 README：[`magic-api-plugins/magic-api-plugin-ai/README.md`](../magic-api-plugins/magic-api-plugin-ai/README.md)
- 二次开发使用指南：[使用指南.md](使用指南.md)
- 本仓库相对官方改动：[本仓库改动说明.md](本仓库改动说明.md)
- 上游「求 skills」：[magic-api#136](https://github.com/ssssssss-team/magic-api/issues/136)
