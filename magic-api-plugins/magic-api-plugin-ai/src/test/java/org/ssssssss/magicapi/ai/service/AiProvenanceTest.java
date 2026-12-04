package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.model.Option;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiProvenanceTest {

	private static final Instant FIXED = Instant.parse("2026-05-04T08:30:00Z");

	private static final Clock FIXED_CLOCK = Clock.fixed(FIXED, ZoneOffset.UTC);

	@Test
	void stampsEmptyDescriptionWithMarker() {
		assertEquals("[AI Generated] Created via /ai/create", AiProvenance.stampDescription(null));
		assertEquals("[AI Generated] Created via /ai/create", AiProvenance.stampDescription("  "));
	}

	@Test
	void prefixesExistingDescriptionOnce() {
		assertEquals("[AI Generated] 用户查询", AiProvenance.stampDescription("用户查询"));
		assertEquals("[AI Generated] already", AiProvenance.stampDescription("[AI Generated] already"));
	}

	@Test
	void stampsCoreOptionsWithUtcTimestamp() {
		List<Option> options = AiProvenance.stampOptions(null, FIXED_CLOCK);
		Map<String, String> values = toMap(options);

		assertEquals("true", values.get(AiProvenance.OPTION_AI_GENERATED));
		assertEquals("2026-05-04T08:30:00Z", values.get(AiProvenance.OPTION_AI_CREATED_AT));
		assertEquals(AiProvenance.SOURCE_VALUE, values.get(AiProvenance.OPTION_AI_SOURCE));
		assertFalse(values.containsKey(AiProvenance.OPTION_AI_PROVIDER));
		assertFalse(values.containsKey(AiProvenance.OPTION_AI_MODEL));
		assertTrue(options.stream().anyMatch(o -> "AI 生成标记".equals(o.getDescription())));
	}

	@Test
	void includesOptionalProviderAndModel() {
		Map<String, Object> body = new HashMap<>();
		body.put("provider", "dashscope");
		body.put("model", "qwen-plus");
		body.put("script", "return db.select('select 1')");

		Map<String, String> values = toMap(AiProvenance.stampOptions(body, FIXED_CLOCK));

		assertEquals("dashscope", values.get(AiProvenance.OPTION_AI_PROVIDER));
		assertEquals("qwen-plus", values.get(AiProvenance.OPTION_AI_MODEL));
		assertEquals("true", values.get(AiProvenance.OPTION_AI_GENERATED));
	}

	@Test
	void ignoresBlankOptionalFields() {
		Map<String, Object> body = new HashMap<>();
		body.put("provider", "  ");
		body.put("model", "");

		Map<String, String> values = toMap(AiProvenance.stampOptions(body, FIXED_CLOCK));

		assertFalse(values.containsKey(AiProvenance.OPTION_AI_PROVIDER));
		assertFalse(values.containsKey(AiProvenance.OPTION_AI_MODEL));
	}

	private static Map<String, String> toMap(List<Option> options) {
		return options.stream().collect(Collectors.toMap(Option::getName, o -> String.valueOf(o.getValue()), (a, b) -> b));
	}
}
