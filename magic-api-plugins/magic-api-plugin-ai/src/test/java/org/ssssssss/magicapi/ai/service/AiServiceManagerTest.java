package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiServiceManagerTest {

	@Test
	void statusPayloadShapeWithoutEchoingApiKey() {
		MagicAiProperties props = new MagicAiProperties();
		props.setEnabled(true);
		props.setActiveProvider("dashscope");
		props.setActiveModel("qwen-plus");
		props.setConnectTimeoutMs(3_000);
		props.setReadTimeoutMs(45_000);

		MagicAiProperties.ProviderConfig dashscope = new MagicAiProperties.ProviderConfig();
		dashscope.setApiKey("sk-secret-should-not-leak");
		dashscope.setModel("qwen-turbo");
		dashscope.setLabel("通义千问");
		Map<String, MagicAiProperties.ProviderConfig> map = new LinkedHashMap<>();
		map.put("dashscope", dashscope);
		props.setProviders(map);

		AiServiceManager manager = new AiServiceManager(props);
		Map<String, Object> status = manager.getStatus();

		assertEquals(true, status.get("enabled"));
		assertEquals("dashscope", status.get("provider"));
		assertEquals("qwen-plus", status.get("model"));
		assertEquals(true, status.get("apiKeyConfigured"));
		assertEquals(3_000, status.get("connectTimeoutMs"));
		assertEquals(45_000, status.get("readTimeoutMs"));
		assertFalse(status.values().stream().anyMatch(v -> String.valueOf(v).contains("sk-secret")));
		assertFalse(status.toString().contains("sk-secret"));
	}

	@Test
	void statusReportsApiKeyNotConfiguredWhenMissing() {
		MagicAiProperties props = new MagicAiProperties();
		props.setEnabled(true);
		MagicAiProperties.ProviderConfig dashscope = new MagicAiProperties.ProviderConfig();
		dashscope.setApiKey("  ");
		dashscope.setModel("qwen-turbo");
		Map<String, MagicAiProperties.ProviderConfig> map = new LinkedHashMap<>();
		map.put("dashscope", dashscope);
		props.setProviders(map);

		Map<String, Object> status = new AiServiceManager(props).getStatus();
		assertEquals(false, status.get("apiKeyConfigured"));
		assertEquals("dashscope", status.get("provider"));
		assertEquals("qwen-turbo", status.get("model"));
	}

	@Test
	void emptyProvidersThrowClearConfigurationError() {
		MagicAiProperties props = new MagicAiProperties();
		props.setEnabled(true);
		AiServiceManager manager = new AiServiceManager(props);

		AiConfigurationException ex = assertThrows(
				AiConfigurationException.class,
				() -> manager.getService(null, null));
		assertTrue(ex.getMessage().contains("未配置"));
	}

	@Test
	void unknownProviderThrowsClearConfigurationError() {
		MagicAiProperties props = new MagicAiProperties();
		MagicAiProperties.ProviderConfig dashscope = new MagicAiProperties.ProviderConfig();
		dashscope.setApiKey("sk-test");
		dashscope.setModel("qwen-turbo");
		Map<String, MagicAiProperties.ProviderConfig> map = new LinkedHashMap<>();
		map.put("dashscope", dashscope);
		props.setProviders(map);

		AiServiceManager manager = new AiServiceManager(props);
		AiConfigurationException ex = assertThrows(
				AiConfigurationException.class,
				() -> manager.getService("missing-provider", "m"));
		assertTrue(ex.getMessage().contains("missing-provider"));
	}
}
