package org.ssssssss.magicapi.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * AI服务管理器，支持按请求动态选择提供商和模型
 */
public class AiServiceManager {

    private static final Logger logger = LoggerFactory.getLogger(AiServiceManager.class);

    private final MagicAiProperties properties;
    private final Map<String, MagicAiProperties.ProviderConfig> providerConfigs;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    private final ConcurrentHashMap<String, AiService> serviceCache = new ConcurrentHashMap<>();

    public AiServiceManager(MagicAiProperties properties) {
        this.properties = properties;
        this.providerConfigs = properties.getEffectiveProviders();
        this.connectTimeoutMs = properties.getConnectTimeoutMs() > 0
                ? properties.getConnectTimeoutMs()
                : AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS;
        this.readTimeoutMs = properties.getReadTimeoutMs() > 0
                ? properties.getReadTimeoutMs()
                : AiHttpSupport.DEFAULT_READ_TIMEOUT_MS;
        logger.info("AI服务管理器初始化，已配置提供商: {}, connectTimeoutMs={}, readTimeoutMs={}",
                providerConfigs.keySet(), connectTimeoutMs, readTimeoutMs);
    }

    /**
     * 根据请求指定的提供商和模型获取AI服务实例
     */
    public AiService getService(String provider, String model) {
        if (providerConfigs == null || providerConfigs.isEmpty()) {
            throw new AiConfigurationException("未配置 AI 提供商，请在 magic-api.ai.providers 或 api-key 中完成配置");
        }
        if (provider == null || provider.isEmpty()) {
            // 使用第一个配置的提供商作为默认
            provider = providerConfigs.keySet().iterator().next();
        }
        String cacheKey = provider + ":" + (model != null ? model : "");
        String finalProvider = provider;
        String finalModel = model;
        return serviceCache.computeIfAbsent(cacheKey, k -> createService(finalProvider, finalModel));
    }

    /**
     * 获取所有已配置的提供商信息（名称、标签、可选模型列表）
     */
    public List<Map<String, Object>> getConfiguredProviders() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, MagicAiProperties.ProviderConfig> entry : providerConfigs.entrySet()) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("key", entry.getKey());
            MagicAiProperties.ProviderConfig config = entry.getValue();
            info.put("label", config.getLabel() != null ? config.getLabel() : entry.getKey());
            info.put("models", config.getModels() != null ? config.getModels() : Collections.emptyList());
            result.add(info);
        }
        return result;
    }

    /**
     * Status payload for GET /ai/status. Never includes apiKey values.
     */
    public Map<String, Object> getStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("enabled", properties.isEnabled());

        String provider = resolveStatusProvider();
        MagicAiProperties.ProviderConfig config = provider == null ? null : providerConfigs.get(provider);
        String model = resolveStatusModel(config);

        status.put("provider", provider);
        status.put("model", model);
        status.put("apiKeyConfigured", isApiKeyConfigured(config));
        status.put("providers", getConfiguredProviders());
        status.put("connectTimeoutMs", connectTimeoutMs);
        status.put("readTimeoutMs", readTimeoutMs);
        return status;
    }

    private String resolveStatusProvider() {
        if (providerConfigs.isEmpty()) {
            return null;
        }
        String active = properties.getActiveProvider();
        if (active != null && !active.isEmpty() && providerConfigs.containsKey(active.toLowerCase())) {
            return active.toLowerCase();
        }
        if (active != null && !active.isEmpty() && providerConfigs.containsKey(active)) {
            return active;
        }
        return providerConfigs.keySet().iterator().next();
    }

    private String resolveStatusModel(MagicAiProperties.ProviderConfig config) {
        String activeModel = properties.getActiveModel();
        if (activeModel != null && !activeModel.isEmpty()) {
            return activeModel;
        }
        if (config != null && config.getModel() != null && !config.getModel().isEmpty()) {
            return config.getModel();
        }
        return properties.getModel();
    }

    private boolean isApiKeyConfigured(MagicAiProperties.ProviderConfig config) {
        if (config != null) {
            String key = config.getApiKey();
            return key != null && !key.trim().isEmpty();
        }
        String legacy = properties.getApiKey();
        return legacy != null && !legacy.trim().isEmpty();
    }

    private AiService createService(String provider, String model) {
        MagicAiProperties.ProviderConfig config = providerConfigs.get(provider);
        if (config == null) {
            throw new AiConfigurationException("未找到提供商配置: " + provider);
        }
        String apiUrl = config.getApiUrl();
        String apiKey = config.getApiKey();
        // 优先使用请求指定的模型，否则使用提供商默认模型
        String effectiveModel = (model != null && !model.isEmpty()) ? model : config.getModel();

        logger.info("创建AI服务实例: 提供商={}, 模型={}", provider, effectiveModel);

        switch (provider.toLowerCase()) {
            case "dashscope":
            case "aliyun":
                return new DashScopeService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
            case "zhipu":
            case "glm":
                return new ZhipuAiService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
            case "minimax":
                return new MiniMaxService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
            case "deepseek":
                return new DeepSeekService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
            case "claude":
            case "anthropic":
                return new ClaudeService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
            case "openai":
            default:
                return new OpenAiService(apiUrl, apiKey, effectiveModel, connectTimeoutMs, readTimeoutMs);
        }
    }
}
