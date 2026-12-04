package org.ssssssss.magicapi.mcp.model;

import java.util.Map;

/**
 * 单个 MCP tool 的内部描述（含调用所需的 Magic API 元数据）。
 */
public class McpToolDescriptor {

	private final String name;
	private final String description;
	private final Map<String, Object> inputSchema;
	private final String method;
	private final String invokePath;
	private final String apiId;
	private final String apiName;

	public McpToolDescriptor(String name, String description, Map<String, Object> inputSchema,
							 String method, String invokePath, String apiId, String apiName) {
		this.name = name;
		this.description = description;
		this.inputSchema = inputSchema;
		this.method = method;
		this.invokePath = invokePath;
		this.apiId = apiId;
		this.apiName = apiName;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Map<String, Object> getInputSchema() {
		return inputSchema;
	}

	public String getMethod() {
		return method;
	}

	public String getInvokePath() {
		return invokePath;
	}

	public String getApiId() {
		return apiId;
	}

	public String getApiName() {
		return apiName;
	}
}
