package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.config.MagicAPIProperties;
import org.ssssssss.magicapi.core.config.Push;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiPushConfigTest {

	@Test
	void disabledWhenAllowlistEmpty() {
		MagicAPIProperties properties = new MagicAPIProperties();
		properties.setPush(new Push());

		Map<String, Object> cfg = AiPushConfig.describe(properties);

		assertEquals(Boolean.FALSE, cfg.get("enabled"));
		assertEquals(Collections.emptyList(), cfg.get("allowedHosts"));
		assertEquals("", cfg.get("suggestedTarget"));
		assertEquals(AiPushConfig.DISABLED_MESSAGE, cfg.get("message"));
		assertEquals("/_magic-api-sync", cfg.get("pushPath"));
	}

	@Test
	void enabledListsNormalizedHostsAndSuggestsHttpsTarget() {
		MagicAPIProperties properties = new MagicAPIProperties();
		properties.setPushPath("/sync/");
		Push push = new Push();
		push.setHttpsOnly(true);
		push.setAllowPrivateTargets(false);
		push.setAllowedHosts(Arrays.asList(" Staging.Example.COM ", "", "api.example.com"));
		properties.setPush(push);

		Map<String, Object> cfg = AiPushConfig.describe(properties);

		assertEquals(Boolean.TRUE, cfg.get("enabled"));
		assertEquals(Boolean.TRUE, cfg.get("httpsOnly"));
		assertEquals(Boolean.FALSE, cfg.get("allowPrivateTargets"));
		assertEquals(Arrays.asList("staging.example.com", "api.example.com"), cfg.get("allowedHosts"));
		assertEquals("/sync", cfg.get("pushPath"));
		assertEquals("https://staging.example.com/sync", cfg.get("suggestedTarget"));
		assertTrue(String.valueOf(cfg.get("message")).contains("/push"));
	}

	@Test
	void nullPropertiesStillSafe() {
		Map<String, Object> cfg = AiPushConfig.describe(null);
		assertFalse((Boolean) cfg.get("enabled"));
		assertEquals(AiPushConfig.DISABLED_MESSAGE, cfg.get("message"));
	}
}
