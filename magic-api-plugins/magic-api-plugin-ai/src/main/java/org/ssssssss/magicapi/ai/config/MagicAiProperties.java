package org.ssssssss.magicapi.ai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI配置属性
 */
@ConfigurationProperties(prefix = "magic-api.ai")
public class MagicAiProperties {

    /**
     * 是否启用AI功能
     */
    private boolean enabled = false;

    /**
     * 默认活跃提供商（无持久化选择时使用）
     */
    private String activeProvider = "openai";

    /**
     * 默认活跃模型（无持久化选择时使用）
     */
    private String activeModel = "";

    /**
     * 多提供商配置，key为提供商名称（如 deepseek、openai、dashscope、zhipu、minimax）
     */
    private Map<String, ProviderConfig> providers = new LinkedHashMap<>();

    // --- 向下兼容：旧的单提供商字段 ---

    /**
     * AI服务提供商类型：openai, deepseek, dashscope, zhipu, minimax
     */
    private String provider = "openai";

    /**
     * API地址
     */
    private String apiUrl = "https://api.openai.com/v1/chat/completions";

    /**
     * API密钥
     */
    private String apiKey;

    /**
     * 使用的模型
     */
    private String model = "gpt-3.5-turbo";

    /**
     * HTTP connect timeout for upstream AI providers (milliseconds).
     */
    private int connectTimeoutMs = 5_000;

    /**
     * HTTP read timeout for upstream AI providers (milliseconds).
     */
    private int readTimeoutMs = 60_000;

    /**
     * Per-user / per-IP token-bucket rate limit for chat/query endpoints.
     */
    private RateLimitConfig rateLimit = new RateLimitConfig();

    /**
     * Schema injection for AI prompts and /ai/schema (table allowlist + Redis key sampling).
     */
    private SchemaConfig schema = new SchemaConfig();

    /**
     * When true, after {@code /ai/create} or a successful {@code /ai/crud/publish} batch,
     * lock the target AI group (cascade via {@code MagicResourceService#lock}, same as group/batch lock).
     * Default {@code false} (opt-in) so iterative AI edits are not frozen unexpectedly.
     */
    private boolean lockAfterPublish = false;

    /**
     * Optional server-side AI chat session store (workspace resource files).
     * Default off so upgrades keep browser {@code localStorage} only.
     */
    private SessionStoreConfig sessionStore = new SessionStoreConfig();

    /**
     * 获取有效的提供商配置。
     * 如果配置了 providers map 则直接返回；
     * 否则从旧的单提供商字段合成一个单条目 map，实现向下兼容。
     */
    public Map<String, ProviderConfig> getEffectiveProviders() {
        if (!providers.isEmpty()) {
            return providers;
        }
        if (provider != null && apiKey != null) {
            ProviderConfig config = new ProviderConfig();
            config.setApiUrl(apiUrl);
            config.setApiKey(apiKey);
            config.setModel(model);
            Map<String, ProviderConfig> map = new LinkedHashMap<>();
            map.put(provider.toLowerCase(), config);
            return map;
        }
        return Collections.emptyMap();
    }

    // --- Getters / Setters ---

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getActiveProvider() {
        return activeProvider;
    }

    public void setActiveProvider(String activeProvider) {
        this.activeProvider = activeProvider;
    }

    public String getActiveModel() {
        return activeModel;
    }

    public void setActiveModel(String activeModel) {
        this.activeModel = activeModel;
    }

    public Map<String, ProviderConfig> getProviders() {
        return providers;
    }

    public void setProviders(Map<String, ProviderConfig> providers) {
        this.providers = providers;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiUrl(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    public void setConnectTimeoutMs(int connectTimeoutMs) {
        this.connectTimeoutMs = connectTimeoutMs;
    }

    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    public void setReadTimeoutMs(int readTimeoutMs) {
        this.readTimeoutMs = readTimeoutMs;
    }

    public RateLimitConfig getRateLimit() {
        return rateLimit;
    }

    public void setRateLimit(RateLimitConfig rateLimit) {
        this.rateLimit = rateLimit;
    }

    public SchemaConfig getSchema() {
        return schema;
    }

    public void setSchema(SchemaConfig schema) {
        this.schema = schema == null ? new SchemaConfig() : schema;
    }

    public boolean isLockAfterPublish() {
        return lockAfterPublish;
    }

    public void setLockAfterPublish(boolean lockAfterPublish) {
        this.lockAfterPublish = lockAfterPublish;
    }

    public SessionStoreConfig getSessionStore() {
        return sessionStore;
    }

    public void setSessionStore(SessionStoreConfig sessionStore) {
        this.sessionStore = sessionStore == null ? new SessionStoreConfig() : sessionStore;
    }

    /**
     * Optional persistence for AI console chat history under the Magic API workspace.
     */
    public static class SessionStoreConfig {

        /**
         * When false (default), {@code /ai/sessions*} returns 400 and the console keeps localStorage only.
         */
        private boolean enabled = false;

        /**
         * Max sessions retained per owner (same ballpark as the console localStorage cap).
         */
        private int maxSessions = 30;

        /**
         * Directory name under the Magic API workspace root (file or DatabaseResource).
         * Must be a single path segment (no {@code /} or {@code ..}).
         */
        private String directory = ".magic-ai-sessions";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getMaxSessions() {
            return maxSessions;
        }

        public void setMaxSessions(int maxSessions) {
            this.maxSessions = maxSessions <= 0 ? 30 : maxSessions;
        }

        public String getDirectory() {
            return directory;
        }

        public void setDirectory(String directory) {
            this.directory = directory == null || directory.trim().isEmpty() ? ".magic-ai-sessions" : directory.trim();
        }
    }

    /**
     * Controls which JDBC tables (and optional Redis key samples) enter AI prompts / schema UI.
     */
    public static class SchemaConfig {

        /**
         * When non-empty, only these table names are kept (case-insensitive; exact match).
         */
        private List<String> includeTables = new ArrayList<>();

        /**
         * Table names to drop from schema (case-insensitive; exact match). Applied after include.
         */
        private List<String> excludeTables = new ArrayList<>();

        /**
         * Whether to SCAN sample Redis keys into schema/prompt. Default off (safer for production).
         */
        private boolean redisKeySample = false;

        /**
         * Max Redis keys to sample when {@link #redisKeySample} is true.
         */
        private int redisKeySampleLimit = 20;

        public List<String> getIncludeTables() {
            return includeTables;
        }

        public void setIncludeTables(List<String> includeTables) {
            this.includeTables = includeTables == null ? new ArrayList<>() : includeTables;
        }

        public List<String> getExcludeTables() {
            return excludeTables;
        }

        public void setExcludeTables(List<String> excludeTables) {
            this.excludeTables = excludeTables == null ? new ArrayList<>() : excludeTables;
        }

        public boolean isRedisKeySample() {
            return redisKeySample;
        }

        public void setRedisKeySample(boolean redisKeySample) {
            this.redisKeySample = redisKeySample;
        }

        public int getRedisKeySampleLimit() {
            return redisKeySampleLimit;
        }

        public void setRedisKeySampleLimit(int redisKeySampleLimit) {
            this.redisKeySampleLimit = redisKeySampleLimit;
        }
    }

    /**
     * Token-bucket rate limit settings.
     */
    public static class RateLimitConfig {

        /**
         * Whether rate limiting is enabled.
         */
        private boolean enabled = true;

        /**
         * Max burst tokens per key.
         */
        private int capacity = 20;

        /**
         * Tokens refilled each period.
         */
        private int refillTokens = 20;

        /**
         * Refill period in milliseconds (default 1 minute).
         */
        private long refillPeriodMs = 60_000L;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public int getCapacity() {
            return capacity;
        }

        public void setCapacity(int capacity) {
            this.capacity = capacity;
        }

        public int getRefillTokens() {
            return refillTokens;
        }

        public void setRefillTokens(int refillTokens) {
            this.refillTokens = refillTokens;
        }

        public long getRefillPeriodMs() {
            return refillPeriodMs;
        }

        public void setRefillPeriodMs(long refillPeriodMs) {
            this.refillPeriodMs = refillPeriodMs;
        }
    }

    /**
     * 单个提供商的配置
     */
    public static class ProviderConfig {

        private String label;

        private String apiUrl;

        private String apiKey;

        private String model;

        private List<String> models = new ArrayList<>();

        public String getLabel() {
            return label;
        }

        public void setLabel(String label) {
            this.label = label;
        }

        public String getApiUrl() {
            return apiUrl;
        }

        public void setApiUrl(String apiUrl) {
            this.apiUrl = apiUrl;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public List<String> getModels() {
            return models;
        }

        public void setModels(List<String> models) {
            this.models = models;
        }
    }
}
