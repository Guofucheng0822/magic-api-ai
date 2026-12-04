<p align="center">
    <img src="https://www.ssssssss.org/images/logo-magic-api.png" width="256">
</p>
<p align="center">
    <a target="_blank" href="https://www.oracle.com/technetwork/java/javase/downloads/index.html"><img src="https://img.shields.io/badge/JDK-17%20%E2%80%93%2021-green.svg" /></a>
    <a href="https://search.maven.org/search?q=g:org.ssssssss%20AND%20a:magic-api">
        <img alt="maven" src="https://img.shields.io/maven-central/v/org.ssssssss/magic-api.svg?style=flat-square">
    </a>
    <a target="_blank" href="https://www.ssssssss.org"><img src="https://img.shields.io/badge/Docs-latest-blue.svg"/></a>
    <a target="_blank" href="https://github.com/ssssssss-team/magic-api/releases"><img src="https://img.shields.io/github/v/tag/ssssssss-team/magic-api?logo=github&label=release"></a>
    <a target="_blank" href="https://gitee.com/ssssssss-team/magic-api"><img src="https://gitee.com/ssssssss-team/magic-api/badge/star.svg?theme=white" /></a>
    <a target="_blank" href="https://github.com/ssssssss-team/magic-api"><img src="https://img.shields.io/github/stars/ssssssss-team/magic-api.svg?style=social"/></a>
    <a target="_blank" href="LICENSE"><img src="https://img.shields.io/:license-MIT-blue.svg"></a>
</p>

[特性](#特性) | [环境要求 / 构建](#环境要求--构建) | [快速开始](#快速开始) | [AI 助手](#ai-助手可选插件) | [使用指南](docs/使用指南.md) | [本 fork 已落地优化](docs/优化记录.md) | [文档/演示](#文档演示) | [示例项目](#示例项目) | <a target="_blank" href="http://ssssssss.org/changelog.html">更新日志</a> | [项目截图](#项目截图) | [交流群](#交流群)

# 简介

magic-api 是一个基于Java的接口快速开发框架，编写接口将通过magic-api提供的UI界面完成，自动映射为HTTP接口，无需定义Controller、Service、Dao、Mapper、XML、VO等Java对象即可完成常见的HTTP API接口开发

本仓库是 [ssssssss-team/magic-api](https://github.com/ssssssss-team/magic-api) 的二次开发 fork：在保留上游能力的基础上，支持 **JDK 17–21** 构建/运行，并提供可选插件 `magic-api-plugin-ai`——在控制台用自然语言对话，结合已加载的**数据源表结构**生成只读查询 / 接口脚本，支持多模型服务、在线执行、结果导出，以及将确认后的查询保存为新接口。详细操作见 [docs/使用指南.md](docs/使用指南.md)、[docs/本仓库改动说明.md](docs/本仓库改动说明.md)。本 fork 相对上游已落地的 AI / 安全 / 平台 / 集群优化清单见 [docs/优化记录.md](docs/优化记录.md)（约 PR #10–#28、#32、#34–#36、#40、#42）。

**二次开发请使用 `develop` 分支。** GitHub 上仍打开、目标为 `master` 的 PR #1 / #2 请忽略（改动已合入 `develop`）；本说明不改变仓库的默认分支设置。AI 示例推荐通义千问（DashScope / Qwen）。

【已有上千家中小型公司使用，上万名开发者用于接口配置开发。上百名开发者参与提交了功能建议，接近20多名贡献者参与。已被gitee长期推荐。从首个版本开始不断优化升级，目前版本稳定，开发者交流群活跃。参与交流QQ群④700818216】

# 特性
- 支持MySQL、MariaDB、Oracle、DB2、PostgreSQL、SQLServer 等支持jdbc规范的数据库
- 支持非关系型数据库Redis、Mongodb
- 支持集群部署、接口自动同步。
- 支持分页查询以及自定义分页查询
- 支持多数据源配置，支持在线配置数据源
- 支持SQL缓存，以及自定义SQL缓存
- 支持自定义JSON结果、自定义分页结果
- 支持对接口权限配置、拦截器等功能
- 支持运行时动态修改数据源
- 支持Swagger接口文档生成
- 基于[magic-script](https://gitee.com/ssssssss-team/magic-script)脚本引擎，动态编译，无需重启，实时发布
- 支持Linq式查询，关联、转换更简单
- 支持数据库事务、SQL支持拼接，占位符，判断等语法
- 支持文件上传、下载、输出图片
- 支持脚本历史版本对比与恢复
- 支持脚本代码自动提示、参数提示、悬浮提示、错误提示
- 支持导入Spring中的Bean、Java中的类
- 支持在线调试
- 支持自定义工具类、自定义模块包、自定义类型扩展、自定义方言、自定义列名转换等自定义操作
- **本 fork**：工具链支持 **JDK 17–21**（字节码 `--release 17`）
- **本 fork**：可选 AI 助手 — 多模型对话（`openai` / `deepseek` / `dashscope` / `zhipu` / `minimax` / `claude`）、数据源 schema 感知、只读查询执行、CSV/Markdown 导出、确认后保存为新接口

# 环境要求 / 构建

- **JDK**：17、18、19、20 或 21（推荐 17 LTS 或 21 LTS）
- **Maven**：3.6.3+
- 字节码以 `--release 17` 编译；完整 reactor（含 `magic-api-servlet-jakarta`、`magic-api-plugin-springdoc`）需要 JDK 17+

二次开发将产物安装到本地 Maven 仓库（先切到 `develop`）：

```bash
git checkout develop && git pull
# 使用 JDK 17+
mvn clean install -DskipTests
```

更多构建说明见 [BUILD.md](BUILD.md)；接入 AI 助手与宿主配置见 [docs/使用指南.md](docs/使用指南.md)。

# 快速开始

## maven引入
```xml
<!-- 以spring-boot-starter的方式引用 -->
<dependency>
	<groupId>org.ssssssss</groupId>
	<artifactId>magic-api-spring-boot-starter</artifactId>
	<version>2.2.2</version>
</dependency>
```
## 修改application.properties

```properties
server.port=9999
#配置web页面入口
magic-api.web=/magic/web
#配置文件存储位置。当以classpath开头时，为只读模式
magic-api.resource.location=/data/magic-api
```

## 在线编辑
访问`http://localhost:9999/magic/web`进行操作

## AI 助手（可选插件）

引入 `magic-api-plugin-ai` 后，可在控制台用 **`Ctrl+Shift+A`** 或数据源树中的 AI 入口打开对话：助手会读取已加载库表的 **schema**，按业务说法生成**只读** magic-script 并执行；查询结果可导出 CSV，接口文档可导出 Markdown；确认后可填写名称/路径/方法保存为**新接口**（不覆盖当前打开的接口）。

配置属性以代码为准（`MagicAiProperties`，前缀 `magic-api.ai`）：**`enabled`**（不是 `enable`）、**`provider`**、**`api-url`**（不是 `base-url`）、**`api-key`**、**`model`**；也支持 `providers` 多提供商映射与 `active-provider` / `active-model`。**默认推荐通义千问（DashScope / Qwen）**；其它厂商见下方附录。

```xml
<!-- 可选：本 fork 的 AI 对话插件 -->
<dependency>
	<groupId>org.ssssssss</groupId>
	<artifactId>magic-api-plugin-ai</artifactId>
	<version>2.2.2</version>
</dependency>
```

### 单提供商（推荐：DashScope / 通义千问）

与示例宿主 [`examples/magic-api-ai-demo`](examples/magic-api-ai-demo/README.md) 一致：

```yaml
magic-api:
  web: /magic/web
  ai:
    # 属性名是 enabled / api-url（不是 enable / base-url）
    enabled: true
    provider: dashscope
    api-url: https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation
    api-key: ${MAGIC_API_AI_API_KEY:}
    model: qwen-plus
```

### 多提供商（`providers` 完整样例）

配置了 `providers` 后，以 map 为准（顶层单提供商字段不再合成）；用 `active-provider` / `active-model` 指定默认选择：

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

`providers` 的 key 还可为 `claude`、`zhipu`、`minimax`。ClickHouse / Redis / Doris / SelectDB 按需另加对应 `magic-api-plugin-*`。

启动前设置环境变量（勿把 Key 写入仓库）：

```bash
export MAGIC_API_AI_API_KEY=sk-xxxxxxxx
```

#### 附录：单提供商 DeepSeek

仅在不需要多厂商时，可把顶层 `provider` 改成 DeepSeek：

```yaml
magic-api:
  ai:
    enabled: true
    provider: deepseek
    api-url: https://api.deepseek.com/chat/completions
    api-key: ${MAGIC_API_AI_API_KEY:}
    model: deepseek-chat
```

- 二次开发步骤与验证清单：[docs/使用指南.md](docs/使用指南.md)
- 插件能力与改动说明：[docs/本仓库改动说明.md](docs/本仓库改动说明.md)、[`magic-api-plugins/magic-api-plugin-ai/README.md`](magic-api-plugins/magic-api-plugin-ai/README.md)
- 内置 AI Skills 目录（匹配规则 / 如何新增 / Cursor 片段）：[docs/AI技能目录.md](docs/AI技能目录.md)

# 文档/演示

- 本 fork 使用指南（构建、AI 接入、验证）：[docs/使用指南.md](docs/使用指南.md)
- 本 fork 已落地优化（AI / 安全 / 平台 / 集群）：[docs/优化记录.md](docs/优化记录.md)
- 本 fork 相对官方改动：[docs/本仓库改动说明.md](docs/本仓库改动说明.md)
- 本 fork AI Skills 目录：[docs/AI技能目录.md](docs/AI技能目录.md)
- 文档地址：[https://ssssssss.org](https://ssssssss.org)
- 在线演示：[https://magic-api.ssssssss.org.cn](https://magic-api.ssssssss.org.cn)

# 示例项目

- **本仓库可运行宿主**（Boot 2.7 + H2 + AI / DashScope）：[`examples/magic-api-ai-demo`](examples/magic-api-ai-demo/README.md)
- 上游官方示例：[magic-api-example](https://gitee.com/ssssssss-team/magic-api-example)

# 项目截图
| ![整体截图](https://images.gitee.com/uploads/images/2021/0711/105714_c1cacf2c_297689.png "整体截图") | ![代码提示](https://images.gitee.com/uploads/images/2021/0711/110448_11b6626b_297689.gif "代码提示") |
|---|---|
| ![DEBUG](https://images.gitee.com/uploads/images/2021/0711/110515_755f178a_297689.gif "DEBUG") | ![参数提示](https://images.gitee.com/uploads/images/2021/0711/110322_9dd6d149_297689.gif "参数提示") |
| ![远程推送](https://images.gitee.com/uploads/images/2021/0711/105803_b53e0d7e_297689.png "远程推送") | ![历史记录](https://images.gitee.com/uploads/images/2021/0711/105910_f2440ea4_297689.png "历史记录") |
| ![数据源](https://images.gitee.com/uploads/images/2021/0711/105846_7ec51a50_297689.png "数据源") | ![全局搜索](https://images.gitee.com/uploads/images/2021/0711/105823_ac18ada7_297689.png "全局搜索") |

# 交流群

| 微信群 | QQ群 |
| ----- | --- |
| <img src="https://www.ssssssss.org/magic-api/images/wxcode.png" alt="作者微信"> | <img src="https://www.ssssssss.org/magic-api/images/qq-group-qrcode.png" alt="QQ群"> |
| 备注：加群，邀您加入群聊| <a href="https://qm.qq.com/cgi-bin/qm/qr?k=38qddUeqrk_x29Xril9a_jxnoCGTmPRF&jump_from=webapi" target="_blank">点击加入QQ群：700818216</a> |
