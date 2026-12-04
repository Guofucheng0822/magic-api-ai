package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.core.config.MagicAPIProperties;
import org.ssssssss.magicapi.core.config.Push;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI console view of outbound {@code /push} allowlist settings (no secrets).
 */
public final class AiPushConfig {

	public static final String DISABLED_MESSAGE = "未配置 magic-api.push.allowed-hosts，出站推送已禁用";

	private AiPushConfig() {
	}

	public static Map<String, Object> describe(MagicAPIProperties properties) {
		Push push = properties == null || properties.getPush() == null ? new Push() : properties.getPush();
		List<String> hosts = normalizeHosts(push.getAllowedHosts());
		boolean enabled = !hosts.isEmpty();
		String pushPath = properties == null || properties.getPushPath() == null || properties.getPushPath().trim().isEmpty()
				? "/_magic-api-sync"
				: normalizePath(properties.getPushPath());

		Map<String, Object> out = new LinkedHashMap<>();
		out.put("enabled", enabled);
		out.put("httpsOnly", push.isHttpsOnly());
		out.put("allowPrivateTargets", push.isAllowPrivateTargets());
		out.put("allowedHosts", hosts);
		out.put("pushPath", pushPath);
		out.put("suggestedTarget", enabled ? suggestedTarget(hosts.get(0), pushPath, push.isHttpsOnly()) : "");
		out.put("message", enabled
				? "可向允许列表中的主机推送当前接口（走工作台 /push，受 SSRF 白名单约束）"
				: DISABLED_MESSAGE);
		return out;
	}

	static List<String> normalizeHosts(List<String> raw) {
		if (raw == null || raw.isEmpty()) {
			return Collections.emptyList();
		}
		return raw.stream()
				.filter(h -> h != null && !h.trim().isEmpty())
				.map(h -> h.trim().toLowerCase(Locale.ROOT))
				.distinct()
				.collect(Collectors.toCollection(ArrayList::new));
	}

	static String normalizePath(String path) {
		String trimmed = path.trim();
		if (!trimmed.startsWith("/")) {
			trimmed = "/" + trimmed;
		}
		if (trimmed.length() > 1 && trimmed.endsWith("/")) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		return trimmed;
	}

	static String suggestedTarget(String host, String pushPath, boolean httpsOnly) {
		String scheme = httpsOnly ? "https" : "http";
		return scheme + "://" + host + pushPath;
	}
}
