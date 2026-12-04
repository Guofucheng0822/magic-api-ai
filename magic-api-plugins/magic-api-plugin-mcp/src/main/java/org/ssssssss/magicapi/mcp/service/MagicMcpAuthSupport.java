package org.ssssssss.magicapi.mcp.service;

import org.apache.commons.lang3.StringUtils;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;

/**
 * MCP 端点鉴权：Bearer 或 X-Magic-Mcp-Token。
 */
public final class MagicMcpAuthSupport {

	public static final String HEADER_TOKEN = "X-Magic-Mcp-Token";

	private MagicMcpAuthSupport() {
	}

	public static boolean isAuthorized(MagicMcpProperties properties, String authorizationHeader, String tokenHeader) {
		if (!properties.isAuthRequired()) {
			return true;
		}
		String expected = properties.getAuthToken();
		if (StringUtils.isBlank(expected)) {
			// 要求鉴权但未配置 token：拒绝，避免误开匿名面。
			return false;
		}
		String presented = extractBearer(authorizationHeader);
		if (StringUtils.isBlank(presented)) {
			presented = tokenHeader;
		}
		return expected.equals(presented);
	}

	static String extractBearer(String authorizationHeader) {
		if (StringUtils.isBlank(authorizationHeader)) {
			return null;
		}
		String value = authorizationHeader.trim();
		if (value.regionMatches(true, 0, "Bearer ", 0, 7)) {
			return value.substring(7).trim();
		}
		return value;
	}
}
