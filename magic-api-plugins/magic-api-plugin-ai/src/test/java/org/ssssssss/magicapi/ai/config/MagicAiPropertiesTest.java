package org.ssssssss.magicapi.ai.config;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicAiPropertiesTest {

	@Test
	void lockAfterPublishDefaultsToFalse() {
		MagicAiProperties props = new MagicAiProperties();
		assertFalse(props.isLockAfterPublish());
		props.setLockAfterPublish(true);
		assertTrue(props.isLockAfterPublish());
	}

	@Test
	void sessionStoreDefaultsDisabled() {
		MagicAiProperties props = new MagicAiProperties();
		assertNotNull(props.getSessionStore());
		assertFalse(props.getSessionStore().isEnabled());
		assertEquals(30, props.getSessionStore().getMaxSessions());
		assertEquals(".magic-ai-sessions", props.getSessionStore().getDirectory());
		props.getSessionStore().setEnabled(true);
		assertTrue(props.getSessionStore().isEnabled());
	}


	@Test
	void effectiveProvidersFromLegacyFields() {
		MagicAiProperties props = new MagicAiProperties();
		props.setProvider("dashscope");
		props.setApiKey("sk-test");
		props.setApiUrl("https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions");
		props.setModel("qwen-plus");

		Map<String, MagicAiProperties.ProviderConfig> providers = props.getEffectiveProviders();
		assertEquals(1, providers.size());
		assertTrue(providers.containsKey("dashscope"));
		assertEquals("sk-test", providers.get("dashscope").getApiKey());
		assertEquals("qwen-plus", providers.get("dashscope").getModel());
	}

	@Test
	void effectiveProvidersPreferExplicitMap() {
		MagicAiProperties props = new MagicAiProperties();
		props.setProvider("openai");
		props.setApiKey("legacy-key");

		MagicAiProperties.ProviderConfig dashscope = new MagicAiProperties.ProviderConfig();
		dashscope.setApiKey("map-key");
		dashscope.setModel("qwen-turbo");
		Map<String, MagicAiProperties.ProviderConfig> map = new LinkedHashMap<>();
		map.put("dashscope", dashscope);
		props.setProviders(map);

		Map<String, MagicAiProperties.ProviderConfig> providers = props.getEffectiveProviders();
		assertEquals(1, providers.size());
		assertEquals("map-key", providers.get("dashscope").getApiKey());
	}

	@Test
	void effectiveProvidersEmptyWithoutKey() {
		MagicAiProperties props = new MagicAiProperties();
		props.setProvider("openai");
		assertTrue(props.getEffectiveProviders().isEmpty());
	}
}
