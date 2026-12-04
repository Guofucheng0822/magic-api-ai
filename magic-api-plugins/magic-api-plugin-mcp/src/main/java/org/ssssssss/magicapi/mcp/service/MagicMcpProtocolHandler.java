package org.ssssssss.magicapi.mcp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.ssssssss.magicapi.core.service.MagicAPIService;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;
import org.ssssssss.magicapi.mcp.model.McpToolDescriptor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * MCP JSON-RPC 子集：initialize / tools/list / tools/call / ping。
 */
public class MagicMcpProtocolHandler {

	private static final Logger logger = LoggerFactory.getLogger(MagicMcpProtocolHandler.class);

	private final MagicMcpProperties properties;
	private final MagicMcpToolRegistry toolRegistry;
	private final MagicAPIService magicAPIService;
	private final ObjectMapper objectMapper;

	public MagicMcpProtocolHandler(MagicMcpProperties properties,
								   MagicMcpToolRegistry toolRegistry,
								   MagicAPIService magicAPIService,
								   ObjectMapper objectMapper) {
		this.properties = properties;
		this.toolRegistry = toolRegistry;
		this.magicAPIService = magicAPIService;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	@SuppressWarnings("unchecked")
	public Map<String, Object> handle(Map<String, Object> request) {
		if (request == null) {
			return error(null, -32600, "Invalid Request");
		}
		Object id = request.get("id");
		String method = stringValue(request.get("method"));
		if (StringUtils.isBlank(method)) {
			return error(id, -32600, "Missing method");
		}
		// notifications have no id and need no response body for MCP; return empty marker
		if (method.startsWith("notifications/")) {
			return notificationAck(id);
		}
		Map<String, Object> params = asMap(request.get("params"));
		try {
			switch (method) {
				case "initialize":
					return result(id, initializeResult());
				case "ping":
					return result(id, Collections.emptyMap());
				case "tools/list":
					return result(id, toolsListResult());
				case "tools/call":
					return result(id, toolsCallResult(params));
				default:
					return error(id, -32601, "Method not found: " + method);
			}
		} catch (Exception e) {
			logger.warn("MCP method {} failed: {}", method, e.getMessage());
			return error(id, -32000, e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
		}
	}

	private Map<String, Object> initializeResult() {
		Map<String, Object> serverInfo = new LinkedHashMap<>();
		serverInfo.put("name", properties.getServerName());
		serverInfo.put("version", properties.getServerVersion());

		Map<String, Object> toolsCap = new LinkedHashMap<>();
		Map<String, Object> capabilities = new LinkedHashMap<>();
		capabilities.put("tools", toolsCap);

		Map<String, Object> result = new LinkedHashMap<>();
		result.put("protocolVersion", properties.getProtocolVersion());
		result.put("capabilities", capabilities);
		result.put("serverInfo", serverInfo);
		return result;
	}

	private Map<String, Object> toolsListResult() {
		List<Map<String, Object>> tools = new ArrayList<>();
		for (McpToolDescriptor descriptor : toolRegistry.listTools()) {
			Map<String, Object> tool = new LinkedHashMap<>();
			tool.put("name", descriptor.getName());
			tool.put("description", descriptor.getDescription());
			tool.put("inputSchema", descriptor.getInputSchema());
			tools.add(tool);
		}
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("tools", tools);
		return result;
	}

	@SuppressWarnings("unchecked")
	private Map<String, Object> toolsCallResult(Map<String, Object> params) {
		String name = stringValue(params.get("name"));
		Map<String, Object> arguments = asMap(params.get("arguments"));
		Optional<McpToolDescriptor> tool = toolRegistry.findByName(name);
		if (!tool.isPresent()) {
			return toolError("Unknown tool: " + name);
		}
		McpToolDescriptor descriptor = tool.get();
		Map<String, Object> context = new LinkedHashMap<>();
		if (arguments != null) {
			for (Map.Entry<String, Object> entry : arguments.entrySet()) {
				if ("headers".equals(entry.getKey()) && entry.getValue() instanceof Map) {
					context.put("header", entry.getValue());
				} else if ("body".equals(entry.getKey())) {
					context.put("body", entry.getValue());
				} else {
					context.put(entry.getKey(), entry.getValue());
				}
			}
		}
		try {
			Object value = magicAPIService.execute(descriptor.getMethod(), descriptor.getInvokePath(), context);
			String text = toText(value);
			Map<String, Object> contentItem = new LinkedHashMap<>();
			contentItem.put("type", "text");
			contentItem.put("text", text);
			Map<String, Object> result = new LinkedHashMap<>();
			result.put("content", Collections.singletonList(contentItem));
			result.put("isError", false);
			return result;
		} catch (Exception e) {
			logger.warn("tools/call {} failed: {}", name, e.getMessage());
			return toolError(e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName());
		}
	}

	private Map<String, Object> toolError(String message) {
		Map<String, Object> contentItem = new LinkedHashMap<>();
		contentItem.put("type", "text");
		contentItem.put("text", message);
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("content", Collections.singletonList(contentItem));
		result.put("isError", true);
		return result;
	}

	private String toText(Object value) {
		if (value == null) {
			return "null";
		}
		if (value instanceof String) {
			return (String) value;
		}
		try {
			return objectMapper.writeValueAsString(value);
		} catch (Exception e) {
			return String.valueOf(value);
		}
	}

	private static Map<String, Object> result(Object id, Map<String, Object> result) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("jsonrpc", "2.0");
		if (id != null) {
			response.put("id", id);
		}
		response.put("result", result);
		return response;
	}

	private static Map<String, Object> error(Object id, int code, String message) {
		Map<String, Object> err = new LinkedHashMap<>();
		err.put("code", code);
		err.put("message", message);
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("jsonrpc", "2.0");
		if (id != null) {
			response.put("id", id);
		}
		response.put("error", err);
		return response;
	}

	private static Map<String, Object> notificationAck(Object id) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("jsonrpc", "2.0");
		response.put("_notification", true);
		if (id != null) {
			response.put("id", id);
		}
		return response;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> asMap(Object value) {
		if (value instanceof Map) {
			return (Map<String, Object>) value;
		}
		return new LinkedHashMap<>();
	}

	private static String stringValue(Object value) {
		return value == null ? null : String.valueOf(value);
	}
}
