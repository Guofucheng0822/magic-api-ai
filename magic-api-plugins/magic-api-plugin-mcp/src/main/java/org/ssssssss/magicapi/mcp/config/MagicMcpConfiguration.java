package org.ssssssss.magicapi.mcp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.ssssssss.magicapi.core.config.MagicAPIProperties;
import org.ssssssss.magicapi.core.config.MagicPluginConfiguration;
import org.ssssssss.magicapi.core.model.Plugin;
import org.ssssssss.magicapi.core.service.MagicAPIService;
import org.ssssssss.magicapi.core.service.MagicResourceService;
import org.ssssssss.magicapi.core.service.impl.RequestMagicDynamicRegistry;
import org.ssssssss.magicapi.mcp.service.MagicMcpProtocolHandler;
import org.ssssssss.magicapi.mcp.service.MagicMcpSessionManager;
import org.ssssssss.magicapi.mcp.service.MagicMcpToolRegistry;
import org.ssssssss.magicapi.mcp.web.MagicMcpController;

/**
 * MCP Server 插件自动配置。仅在 magic-api.mcp.enabled=true 时生效。
 */
@Configuration
@EnableConfigurationProperties(MagicMcpProperties.class)
@ConditionalOnProperty(prefix = "magic-api.mcp", name = "enabled", havingValue = "true")
public class MagicMcpConfiguration implements MagicPluginConfiguration {

	private static final Logger logger = LoggerFactory.getLogger(MagicMcpConfiguration.class);

	private final MagicMcpProperties properties;

	public MagicMcpConfiguration(MagicMcpProperties properties) {
		this.properties = properties;
		logger.info("Magic MCP Server 已启用，base-path={}", properties.getBasePath());
		if (properties.isAuthRequired() && (properties.getAuthToken() == null || properties.getAuthToken().isEmpty())) {
			logger.warn("magic-api.mcp.auth-token 未配置且 allow-anonymous=false：所有 MCP 请求将返回 401");
		}
		if (properties.getPathAllowlist() == null || properties.getPathAllowlist().isEmpty()) {
			logger.warn("magic-api.mcp.path-allowlist 为空：tools/list 将返回空列表（fail-closed）");
		}
	}

	@Bean
	public MagicMcpToolRegistry magicMcpToolRegistry(RequestMagicDynamicRegistry requestMagicDynamicRegistry,
													 MagicResourceService magicResourceService,
													 MagicAPIProperties magicAPIProperties) {
		return new MagicMcpToolRegistry(properties, requestMagicDynamicRegistry, magicResourceService,
				magicAPIProperties.getPrefix());
	}

	@Bean
	public MagicMcpSessionManager magicMcpSessionManager() {
		return new MagicMcpSessionManager();
	}

	@Bean
	public MagicMcpProtocolHandler magicMcpProtocolHandler(MagicMcpToolRegistry toolRegistry,
														   MagicAPIService magicAPIService,
														   ObjectProvider<ObjectMapper> objectMapper) {
		return new MagicMcpProtocolHandler(properties, toolRegistry, magicAPIService,
				objectMapper.getIfAvailable(ObjectMapper::new));
	}

	@Bean
	public MagicMcpController magicMcpController(MagicMcpProtocolHandler protocolHandler,
												 MagicMcpSessionManager sessionManager,
												 ObjectProvider<ObjectMapper> objectMapper) {
		return new MagicMcpController(properties, protocolHandler, sessionManager,
				objectMapper.getIfAvailable(ObjectMapper::new));
	}

	@Override
	public Plugin plugin() {
		return new Plugin("MCP Server");
	}
}
