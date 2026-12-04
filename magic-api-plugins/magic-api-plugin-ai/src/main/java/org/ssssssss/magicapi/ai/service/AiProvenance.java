package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.core.model.Option;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Stamps AI-created ApiInfo with provenance so audits can tell them apart.
 * Uses description text plus custom option keys (console Options panel is free-form).
 */
public final class AiProvenance {

	public static final String DESCRIPTION_MARKER = "[AI Generated]";

	public static final String OPTION_AI_GENERATED = "ai_generated";

	public static final String OPTION_AI_CREATED_AT = "ai_created_at";

	public static final String OPTION_AI_SOURCE = "ai_source";

	public static final String OPTION_AI_PROVIDER = "ai_provider";

	public static final String OPTION_AI_MODEL = "ai_model";

	public static final String SOURCE_VALUE = "magic-api-plugin-ai";

	private static final String DEFAULT_DESCRIPTION = DESCRIPTION_MARKER + " Created via /ai/create";

	private AiProvenance() {
	}

	/**
	 * Ensures description carries the AI marker without duplicating it.
	 */
	public static String stampDescription(String description) {
		if (description == null || description.trim().isEmpty()) {
			return DEFAULT_DESCRIPTION;
		}
		String trimmed = description.trim();
		if (trimmed.contains(DESCRIPTION_MARKER)) {
			return trimmed;
		}
		return DESCRIPTION_MARKER + " " + trimmed;
	}

	/**
	 * Builds provenance options; optional {@code provider}/{@code model} from create body.
	 */
	public static List<Option> stampOptions(Map<String, Object> body) {
		return stampOptions(body, Clock.systemUTC());
	}

	static List<Option> stampOptions(Map<String, Object> body, Clock clock) {
		Instant createdAt = Instant.now(clock == null ? Clock.systemUTC() : clock);
		List<Option> options = new ArrayList<>();
		options.add(new Option(OPTION_AI_GENERATED, "true", "AI 生成标记"));
		options.add(new Option(OPTION_AI_CREATED_AT, createdAt.toString(), "AI 创建时间 (UTC)"));
		options.add(new Option(OPTION_AI_SOURCE, SOURCE_VALUE, "AI 来源插件"));
		String provider = text(body == null ? null : body.get("provider"));
		if (provider != null) {
			options.add(new Option(OPTION_AI_PROVIDER, provider, "AI Provider"));
		}
		String model = text(body == null ? null : body.get("model"));
		if (model != null) {
			options.add(new Option(OPTION_AI_MODEL, model, "AI Model"));
		}
		return options;
	}

	private static String text(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		return text.isEmpty() ? null : text;
	}
}
