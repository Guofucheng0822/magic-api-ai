package org.ssssssss.magicapi.ai.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.ssssssss.magicapi.ai.service.AiRateLimiter;
import org.ssssssss.magicapi.ai.service.AiServiceManager;
import org.ssssssss.magicapi.ai.service.AiSessionStore;
import org.ssssssss.magicapi.ai.web.MagicAiController;
import org.ssssssss.magicapi.core.config.MagicAPIProperties;
import org.ssssssss.magicapi.core.config.MagicPluginConfiguration;
import org.ssssssss.magicapi.core.model.Plugin;
import org.ssssssss.magicapi.core.web.MagicControllerRegister;

/**
 * AI模块配置类
 */
@Configuration
@ComponentScan("org.ssssssss.magicapi.ai.service")
@EnableConfigurationProperties(MagicAiProperties.class)
@ConditionalOnProperty(prefix = "magic-api.ai", name = "enabled", havingValue = "true")
public class MagicAiConfiguration implements MagicPluginConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(MagicAiConfiguration.class);

    private final MagicAiProperties properties;

    private final MagicAPIProperties magicApiProperties;

    public MagicAiConfiguration(MagicAiProperties properties, MagicAPIProperties magicApiProperties) {
        this.properties = properties;
        this.magicApiProperties = magicApiProperties;
        logger.info("Magic AI Coding 模块已启用");
    }

    @Bean
    public AiServiceManager aiServiceManager() {
        return new AiServiceManager(properties);
    }

    @Bean
    public AiRateLimiter aiRateLimiter() {
        return new AiRateLimiter(properties.getRateLimit());
    }

    @Override
    public Plugin plugin() {
        return new Plugin("AI Coding", "MagicAI", "magic-ai.1.0.0.iife.js");
    }

    @Override
    public MagicControllerRegister controllerRegister() {
        AiServiceManager manager = aiServiceManager();
        AiRateLimiter limiter = aiRateLimiter();
        return (mapping, configuration) -> {
            AiSessionStore sessionStore = new AiSessionStore(properties.getSessionStore(), configuration.getWorkspace());
            mapping.registerController(new MagicAiController(configuration, manager, limiter, magicApiProperties, sessionStore));
            logger.info("AI Coding 控制器已注册 (session-store.enabled={})", properties.getSessionStore().isEnabled());
        };
    }
}
