package org.ssssssss.magicapi.ai.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;
import org.ssssssss.magicapi.ai.model.AiSession;
import org.ssssssss.magicapi.ai.service.AiConfigurationException;
import org.ssssssss.magicapi.ai.service.AiPushConfig;
import org.ssssssss.magicapi.ai.service.AiRateLimiter;
import org.ssssssss.magicapi.ai.service.AiService;
import org.ssssssss.magicapi.ai.service.AiServiceManager;
import org.ssssssss.magicapi.ai.service.AiSessionStore;
import org.ssssssss.magicapi.ai.service.ApiCreateService;
import org.ssssssss.magicapi.ai.service.CatalogExportService;
import org.ssssssss.magicapi.ai.service.CrudDraftService;
import org.ssssssss.magicapi.ai.service.DatasourceSchemaService;
import org.ssssssss.magicapi.ai.service.DatasourceStatusHints;
import org.ssssssss.magicapi.ai.service.ScriptQueryService;
import org.ssssssss.magicapi.core.annotation.Valid;
import org.ssssssss.magicapi.core.config.Constants;
import org.ssssssss.magicapi.core.config.MagicAPIProperties;
import org.ssssssss.magicapi.core.config.MagicConfiguration;
import org.ssssssss.magicapi.core.context.MagicUser;
import org.ssssssss.magicapi.core.interceptor.Authorization;
import org.ssssssss.magicapi.core.model.JsonBean;
import org.ssssssss.magicapi.core.servlet.MagicHttpServletRequest;
import org.ssssssss.magicapi.core.web.MagicController;
import org.ssssssss.magicapi.core.web.MagicExceptionHandler;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI Coding 控制器
 */
public class MagicAiController extends MagicController implements MagicExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(MagicAiController.class);

    private static final String RATE_LIMIT_MESSAGE = "请求过于频繁，请稍后再试";

    private final AiServiceManager aiServiceManager;
    private final AiRateLimiter rateLimiter;
    private final MagicAPIProperties magicApiProperties;
    private final AiSessionStore sessionStore;

    private final ExecutorService executor = Executors.newCachedThreadPool();

    private final ObjectMapper objectMapper = new ObjectMapper();

    public MagicAiController(MagicConfiguration configuration,
                             AiServiceManager aiServiceManager,
                             AiRateLimiter rateLimiter,
                             MagicAPIProperties magicApiProperties,
                             AiSessionStore sessionStore) {
        super(configuration);
        this.aiServiceManager = aiServiceManager;
        this.rateLimiter = rateLimiter;
        this.magicApiProperties = magicApiProperties;
        this.sessionStore = sessionStore;
    }

    /**
     * AI 插件状态：enabled / provider / model / apiKeyConfigured，以及数据源可达性摘要（不回传密钥 / JDBC URL）。
     */
    @GetMapping("/ai/status")
    @ResponseBody
    @Valid
    public JsonBean<Map<String, Object>> status() {
        Map<String, Object> payload = new LinkedHashMap<>(aiServiceManager.getStatus());
        payload.putAll(DatasourceStatusHints.summarize(configuration.getMagicDynamicDataSource()));
        if (sessionStore != null) {
            payload.putAll(sessionStore.describeStatus());
        } else {
            payload.put("sessionStoreEnabled", false);
        }
        return new JsonBean<>(payload);
    }

    /**
     * Outbound push allowlist for the AI console (hosts / https-only / suggested target).
     * Actual push still goes through workbench {@code POST /push} with {@code Authorization.PUSH}.
     */
    @GetMapping("/ai/push/config")
    @ResponseBody
    @Valid(authorization = Authorization.PUSH)
    public JsonBean<Map<String, Object>> pushConfig() {
        return new JsonBean<>(AiPushConfig.describe(magicApiProperties));
    }

    /**
     * AI对话接口（同步），provider和model由前端每次请求携带
     */
    @PostMapping("/ai/chat")
    @ResponseBody
    @Valid
    public ResponseEntity<JsonBean<AiChatResponse>> chat(@RequestBody AiChatRequest request,
                                                         MagicHttpServletRequest httpRequest) {
        ResponseEntity<JsonBean<AiChatResponse>> limited = rejectIfRateLimited(httpRequest);
        if (limited != null) {
            return limited;
        }
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(new JsonBean<>(400, "消息内容不能为空"));
        }
        try {
            AiChatResponse response = aiServiceManager.getService(request.getProvider(), request.getModel()).chat(request);
            return ResponseEntity.ok(new JsonBean<>(response));
        } catch (AiConfigurationException e) {
            return ResponseEntity.badRequest().body(new JsonBean<>(400, e.getMessage()));
        }
    }

    /**
     * AI对话接口（流式SSE），逐块推送AI回复
     */
    @PostMapping(value = "/ai/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @ResponseBody
    @Valid
    public Object chatStream(@RequestBody AiChatRequest request, MagicHttpServletRequest httpRequest) {
        if (!rateLimiter.tryAcquire(rateLimitKey(httpRequest))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new JsonBean<>(429, RATE_LIMIT_MESSAGE));
        }
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new JsonBean<>(400, "消息内容不能为空"));
        }
        final AiService service;
        try {
            service = aiServiceManager.getService(request.getProvider(), request.getModel());
        } catch (AiConfigurationException e) {
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new JsonBean<>(400, e.getMessage()));
        }
        SseEmitter emitter = new SseEmitter(120_000L);
        executor.execute(() -> {
            try {
                service.chatStream(request, token -> {
                    try {
                        // 手动 JSON 编码，确保换行符等被转义为 \n
                        // StringHttpMessageConverter 优先级高于 Jackson，直接写已编码的字符串
                        String jsonToken = objectMapper.writeValueAsString(token);
                        emitter.send(SseEmitter.event().data(jsonToken));
                    } catch (IOException e) {
                        emitter.completeWithError(e);
                    }
                });
                emitter.send(SseEmitter.event().name("done").data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                logger.error("流式AI服务调用异常", e);
                try {
                    emitter.send(SseEmitter.event().name("error").data(e.getMessage()));
                    emitter.complete();
                } catch (IOException ignored) {
                    emitter.completeWithError(e);
                }
            }
        });
        return emitter;
    }

    /**
     * 获取已配置的提供商列表（含模型列表），供前端选择器使用
     */
    @PostMapping("/ai/config/get")
    @ResponseBody
    @Valid
    public JsonBean<List<Map<String, Object>>> getProviders() {
        return new JsonBean<>(aiServiceManager.getConfiguredProviders());
    }

    @GetMapping("/ai/datasources")
    @ResponseBody
    @Valid
    public JsonBean<List<Map<String, String>>> datasources() {
        DatasourceSchemaService service = DatasourceSchemaService.get();
        if (service == null) {
            return new JsonBean<>(java.util.Collections.emptyList());
        }
        return new JsonBean<>(service.optionalSources());
    }

    @GetMapping("/ai/schema")
    @ResponseBody
    @Valid(authorization = Authorization.VIEW)
    public JsonBean<List<Map<String, Object>>> schema() {
        DatasourceSchemaService service = DatasourceSchemaService.get();
        if (service == null) {
            return new JsonBean<>(-1, "表结构服务未就绪");
        }
        return new JsonBean<>(service.describe());
    }

    @PostMapping("/ai/query")
    @ResponseBody
    @Valid(authorization = Authorization.VIEW)
    public ResponseEntity<JsonBean<Map<String, Object>>> query(@RequestBody Map<String, String> body,
                                                               MagicHttpServletRequest httpRequest) {
        if (!rateLimiter.tryAcquire(rateLimitKey(httpRequest))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new JsonBean<>(429, RATE_LIMIT_MESSAGE));
        }
        try {
            return ResponseEntity.ok(new JsonBean<>(ScriptQueryService.run(body == null ? null : body.get("script"))));
        } catch (Exception e) {
            logger.warn("AI 查询失败: {}", e.getMessage());
            return ResponseEntity.badRequest().body(new JsonBean<>(-1, e.getMessage()));
        }
    }

    @PostMapping("/ai/export")
    @Valid(authorization = Authorization.DOWNLOAD)
    public ResponseEntity<byte[]> export(@RequestBody Map<String, String> body) {
        try {
            byte[] csv = ScriptQueryService.exportCsv(body == null ? null : body.get("script"));
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"query.csv\"")
                    .contentType(new MediaType("text", "csv", java.nio.charset.StandardCharsets.UTF_8))
                    .body(csv);
        } catch (Exception e) {
            logger.warn("AI 导出失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(e.getMessage() == null ? "导出失败".getBytes(java.nio.charset.StandardCharsets.UTF_8) : e.getMessage().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    @PostMapping("/ai/create")
    @ResponseBody
    @Valid(authorization = Authorization.SAVE, readonly = false)
	public JsonBean<Map<String, String>> create(@RequestBody Map<String, Object> body) {
        try {
            return new JsonBean<>(ApiCreateService.get().create(body));
        } catch (Exception e) {
            logger.warn("新建接口失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Schema → per-table list/get/create/update[/delete] Magic-script drafts (not published).
     * Requires VIEW. Prefer reviewing drafts or downloading .ms zip before SAVE publish.
     */
    @PostMapping("/ai/crud/draft")
    @ResponseBody
    @Valid(authorization = Authorization.VIEW)
    public JsonBean<Map<String, Object>> crudDraft(@RequestBody(required = false) Map<String, Object> body) {
        try {
            return new JsonBean<>(CrudDraftService.get().draft(body));
        } catch (Exception e) {
            logger.warn("生成 CRUD 草稿失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Download CRUD drafts as a zip of {@code .ms} files (IDE / Cursor friendly).
     */
    @PostMapping("/ai/crud/download")
    @Valid(authorization = Authorization.DOWNLOAD)
    public ResponseEntity<byte[]> crudDownload(@RequestBody(required = false) Map<String, Object> body) {
        try {
            byte[] zip = CrudDraftService.get().downloadZip(body);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"magic-crud-drafts.zip\"")
                    .contentType(new MediaType("application", "zip"))
                    .body(zip);
        } catch (Exception e) {
            logger.warn("下载 CRUD 草稿失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(e.getMessage() == null
                            ? "下载失败".getBytes(java.nio.charset.StandardCharsets.UTF_8)
                            : e.getMessage().getBytes(java.nio.charset.StandardCharsets.UTF_8));
        }
    }

    /**
     * Opt-in publish of selected CRUD drafts. Requires SAVE (same as /ai/create); not auto-run by draft.
     */
    @PostMapping("/ai/crud/publish")
    @ResponseBody
    @Valid(authorization = Authorization.SAVE, readonly = false)
    public JsonBean<Map<String, Object>> crudPublish(@RequestBody Map<String, Object> body) {
        try {
            return new JsonBean<>(CrudDraftService.get().publish(body));
        } catch (Exception e) {
            logger.warn("发布 CRUD 草稿失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Batch API catalog preview (Markdown + OpenAPI Swagger 2.0 + LLM context). Upstream #127.
     * Optional body: {@code groups}/{@code groupIds}, {@code title}, {@code prefix}, {@code basePath}, {@code includeExamples}.
     */
    @PostMapping("/ai/catalog")
    @ResponseBody
    @Valid(authorization = Authorization.VIEW)
    public JsonBean<Map<String, Object>> catalogPreview(@RequestBody(required = false) Map<String, Object> body) {
        try {
            return new JsonBean<>(CatalogExportService.get().preview(configuration, body));
        } catch (Exception e) {
            logger.warn("预览 API 目录失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Download full-project (or group-filtered) Markdown catalog.
     */
    @PostMapping("/ai/catalog/markdown")
    @Valid(authorization = Authorization.DOWNLOAD)
    public ResponseEntity<byte[]> catalogMarkdown(@RequestBody(required = false) Map<String, Object> body) {
        try {
            byte[] bytes = CatalogExportService.get().markdownBytes(configuration, body);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"magic-api-catalog.md\"")
                    .contentType(new MediaType("text", "markdown", java.nio.charset.StandardCharsets.UTF_8))
                    .body(bytes);
        } catch (Exception e) {
            logger.warn("导出 Markdown 目录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(messageBytes(e));
        }
    }

    /**
     * Download Swagger 2.0 OpenAPI JSON (same document flavor as swagger/springdoc plugins).
     */
    @PostMapping("/ai/catalog/openapi")
    @Valid(authorization = Authorization.DOWNLOAD)
    public ResponseEntity<byte[]> catalogOpenApi(@RequestBody(required = false) Map<String, Object> body) {
        try {
            byte[] bytes = CatalogExportService.get().openApiBytes(configuration, body);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"magic-api-openapi.json\"")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(bytes);
        } catch (Exception e) {
            logger.warn("导出 OpenAPI 目录失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(messageBytes(e));
        }
    }

    /**
     * Download AI context pack zip: README + catalog.md + context.md + openapi.json.
     */
    @PostMapping("/ai/catalog/context-pack")
    @Valid(authorization = Authorization.DOWNLOAD)
    public ResponseEntity<byte[]> catalogContextPack(@RequestBody(required = false) Map<String, Object> body) {
        try {
            byte[] zip = CatalogExportService.get().contextPackZip(configuration, body);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"magic-api-context-pack.zip\"")
                    .contentType(new MediaType("application", "zip"))
                    .body(zip);
        } catch (Exception e) {
            logger.warn("导出 AI context pack 失败: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(messageBytes(e));
        }
    }

    /**
     * List AI chat sessions for the current user (optional server store).
     */
    @GetMapping("/ai/sessions")
    @ResponseBody
    @Valid
    public JsonBean<List<AiSession>> listSessions(MagicHttpServletRequest httpRequest) {
        try {
            return new JsonBean<>(sessionStore.list(sessionOwner(httpRequest)));
        } catch (IllegalStateException e) {
            return new JsonBean<>(400, e.getMessage());
        } catch (Exception e) {
            logger.warn("列出 AI 会话失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Replace all sessions for the current user (console sync; capped by maxSessions).
     */
    @PutMapping("/ai/sessions")
    @ResponseBody
    @Valid
    public JsonBean<List<AiSession>> replaceSessions(@RequestBody(required = false) Map<String, Object> body,
                                                     MagicHttpServletRequest httpRequest) {
        try {
            List<AiSession> sessions = body == null ? null : objectMapper.convertValue(body.get("sessions"),
                    objectMapper.getTypeFactory().constructCollectionType(List.class, AiSession.class));
            return new JsonBean<>(sessionStore.replaceAll(sessionOwner(httpRequest), sessions));
        } catch (IllegalStateException e) {
            return new JsonBean<>(400, e.getMessage());
        } catch (Exception e) {
            logger.warn("同步 AI 会话失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    /**
     * Create or upsert one session.
     */
    @PostMapping("/ai/sessions")
    @ResponseBody
    @Valid
    public JsonBean<AiSession> saveSession(@RequestBody AiSession body, MagicHttpServletRequest httpRequest) {
        try {
            return new JsonBean<>(sessionStore.save(sessionOwner(httpRequest), body == null ? new AiSession() : body));
        } catch (IllegalStateException e) {
            return new JsonBean<>(400, e.getMessage());
        } catch (Exception e) {
            logger.warn("保存 AI 会话失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    @GetMapping("/ai/sessions/{id}")
    @ResponseBody
    @Valid
    public JsonBean<AiSession> getSession(@PathVariable("id") String id, MagicHttpServletRequest httpRequest) {
        try {
            AiSession session = sessionStore.get(sessionOwner(httpRequest), id);
            if (session == null) {
                return new JsonBean<>(404, "会话不存在");
            }
            return new JsonBean<>(session);
        } catch (IllegalStateException e) {
            return new JsonBean<>(400, e.getMessage());
        } catch (Exception e) {
            logger.warn("读取 AI 会话失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    @DeleteMapping("/ai/sessions/{id}")
    @ResponseBody
    @Valid
    public JsonBean<Boolean> deleteSession(@PathVariable("id") String id, MagicHttpServletRequest httpRequest) {
        try {
            return new JsonBean<>(sessionStore.delete(sessionOwner(httpRequest), id));
        } catch (IllegalStateException e) {
            return new JsonBean<>(400, e.getMessage());
        } catch (Exception e) {
            logger.warn("删除 AI 会话失败: {}", e.getMessage());
            return new JsonBean<>(-1, e.getMessage());
        }
    }

    private String sessionOwner(MagicHttpServletRequest request) {
        if (request != null) {
            Object userAttr = request.getAttribute(Constants.ATTRIBUTE_MAGIC_USER);
            if (userAttr instanceof MagicUser) {
                MagicUser user = (MagicUser) userAttr;
                if (user.getUsername() != null && !user.getUsername().trim().isEmpty()) {
                    return user.getUsername().trim();
                }
                if (user.getId() != null && !user.getId().trim().isEmpty()) {
                    return user.getId().trim();
                }
            }
        }
        return "anonymous";
    }

    private static byte[] messageBytes(Exception e) {
        String msg = e.getMessage() == null ? "导出失败" : e.getMessage();
        return msg.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    private ResponseEntity<JsonBean<AiChatResponse>> rejectIfRateLimited(MagicHttpServletRequest httpRequest) {
        if (!rateLimiter.tryAcquire(rateLimitKey(httpRequest))) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(new JsonBean<>(429, RATE_LIMIT_MESSAGE));
        }
        return null;
    }

    private String rateLimitKey(MagicHttpServletRequest request) {
        if (request != null) {
            Object userAttr = request.getAttribute(Constants.ATTRIBUTE_MAGIC_USER);
            if (userAttr instanceof MagicUser) {
                MagicUser user = (MagicUser) userAttr;
                if (user.getId() != null && !user.getId().isEmpty()) {
                    return "user:" + user.getId();
                }
                if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                    return "user:" + user.getUsername();
                }
            }
            String ip = request.getRemoteAddr();
            if (ip != null && !ip.isEmpty()) {
                return "ip:" + ip;
            }
        }
        return "anonymous";
    }
}
