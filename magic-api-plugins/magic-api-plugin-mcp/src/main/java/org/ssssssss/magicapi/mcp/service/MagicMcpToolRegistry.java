package org.ssssssss.magicapi.mcp.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.util.AntPathMatcher;
import org.ssssssss.magicapi.core.model.ApiInfo;
import org.ssssssss.magicapi.core.model.BaseDefinition;
import org.ssssssss.magicapi.core.model.Parameter;
import org.ssssssss.magicapi.core.model.Path;
import org.ssssssss.magicapi.core.service.MagicResourceService;
import org.ssssssss.magicapi.core.service.impl.RequestMagicDynamicRegistry;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;
import org.ssssssss.magicapi.mcp.model.McpToolDescriptor;
import org.ssssssss.magicapi.utils.PathUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 将已注册的 Magic HTTP API 映射为 MCP tools，并按白名单过滤。
 */
public class MagicMcpToolRegistry {

	private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

	private final MagicMcpProperties properties;
	private final RequestMagicDynamicRegistry requestMagicDynamicRegistry;
	private final MagicResourceService magicResourceService;
	private final String apiPrefix;

	public MagicMcpToolRegistry(MagicMcpProperties properties,
								RequestMagicDynamicRegistry requestMagicDynamicRegistry,
								MagicResourceService magicResourceService,
								String apiPrefix) {
		this.properties = properties;
		this.requestMagicDynamicRegistry = requestMagicDynamicRegistry;
		this.magicResourceService = magicResourceService;
		this.apiPrefix = StringUtils.defaultIfBlank(apiPrefix, "");
	}

	public List<McpToolDescriptor> listTools() {
		List<String> pathAllow = properties.getPathAllowlist();
		if (pathAllow == null || pathAllow.isEmpty()) {
			return Collections.emptyList();
		}
		Set<String> methodAllow = normalizeMethods(properties.getMethodAllowlist());
		List<ApiInfo> apis = requestMagicDynamicRegistry.mappings();
		List<McpToolDescriptor> tools = new ArrayList<>();
		Set<String> usedNames = new LinkedHashSet<>();
		int limit = Math.max(1, properties.getMaxTools());
		for (ApiInfo info : apis) {
			if (tools.size() >= limit) {
				break;
			}
			String method = Objects.toString(info.getMethod(), "GET").toUpperCase(Locale.ROOT);
			if (!methodAllow.isEmpty() && !methodAllow.contains(method)) {
				continue;
			}
			String invokePath = buildInvokePath(info);
			if (!isPathAllowed(invokePath, pathAllow)) {
				continue;
			}
			String name = uniqueToolName(method, invokePath, info.getId(), usedNames);
			String description = buildDescription(info, method, invokePath);
			tools.add(new McpToolDescriptor(name, description, buildInputSchema(info), method, invokePath,
					info.getId(), info.getName()));
		}
		return tools;
	}

	public Optional<McpToolDescriptor> findByName(String toolName) {
		if (StringUtils.isBlank(toolName)) {
			return Optional.empty();
		}
		return listTools().stream().filter(t -> toolName.equals(t.getName())).findFirst();
	}

	boolean isPathAllowed(String invokePath, List<String> patterns) {
		String normalized = normalizePath(invokePath);
		for (String pattern : patterns) {
			if (StringUtils.isBlank(pattern)) {
				continue;
			}
			String p = normalizePath(pattern);
			if (PATH_MATCHER.match(p, normalized) || PATH_MATCHER.match(p, "/" + normalized)) {
				return true;
			}
		}
		return false;
	}

	String buildInvokePath(ApiInfo info) {
		String groupPath = magicResourceService.getGroupPath(info.getGroupId());
		return PathUtils.replaceSlash("/" + Objects.toString(groupPath, "") + "/" + Objects.toString(info.getPath(), ""));
	}

	String uniqueToolName(String method, String invokePath, String apiId, Set<String> usedNames) {
		String base = sanitizeToolName(method + "_" + invokePath);
		if (base.isEmpty()) {
			base = "magic_api";
		}
		if (base.length() > 48) {
			base = base.substring(0, 48);
		}
		String candidate = base;
		if (!usedNames.contains(candidate)) {
			usedNames.add(candidate);
			return candidate;
		}
		String suffix = StringUtils.defaultIfBlank(apiId, "x");
		if (suffix.length() > 8) {
			suffix = suffix.substring(0, 8);
		}
		candidate = sanitizeToolName(base + "_" + suffix);
		int i = 2;
		while (usedNames.contains(candidate)) {
			candidate = sanitizeToolName(base + "_" + suffix + "_" + i);
			i++;
		}
		usedNames.add(candidate);
		return candidate;
	}

	static String sanitizeToolName(String raw) {
		String s = Objects.toString(raw, "")
				.toLowerCase(Locale.ROOT)
				.replaceAll("[^a-z0-9_-]+", "_")
				.replaceAll("_+", "_")
				.replaceAll("^_+|_+$", "");
		if (s.length() > 64) {
			s = s.substring(0, 64).replaceAll("_+$", "");
		}
		return s;
	}

	private String buildDescription(ApiInfo info, String method, String invokePath) {
		StringBuilder sb = new StringBuilder();
		sb.append(StringUtils.defaultIfBlank(info.getName(), "Magic API"));
		if (StringUtils.isNotBlank(info.getDescription())) {
			sb.append(" — ").append(info.getDescription());
		}
		sb.append(" [").append(method).append(" ").append(invokePath).append("]");
		return sb.toString();
	}

	@SuppressWarnings("unchecked")
	Map<String, Object> buildInputSchema(ApiInfo info) {
		Map<String, Object> schema = new LinkedHashMap<>();
		schema.put("type", "object");
		Map<String, Object> properties = new LinkedHashMap<>();
		List<String> required = new ArrayList<>();

		for (Parameter parameter : safeList(info.getParameters())) {
			addProperty(properties, required, parameter.getName(), parameter.getDescription(),
					javascriptType(parameter), parameter.isRequired());
		}
		for (Path path : safeList(info.getPaths())) {
			addProperty(properties, required, path.getName(), path.getDescription(),
					javascriptType(path), path.isRequired());
		}
		if (info.getRequestBodyDefinition() != null
				|| StringUtils.isNotBlank(info.getRequestBody())) {
			Map<String, Object> body = new LinkedHashMap<>();
			body.put("type", "object");
			body.put("description", "JSON request body（对应脚本中的 body 变量）");
			if (info.getRequestBodyDefinition() != null
					&& info.getRequestBodyDefinition().getChildren() != null
					&& !info.getRequestBodyDefinition().getChildren().isEmpty()) {
				Map<String, Object> bodyProps = new LinkedHashMap<>();
				List<String> bodyRequired = new ArrayList<>();
				for (BaseDefinition child : info.getRequestBodyDefinition().getChildren()) {
					addProperty(bodyProps, bodyRequired, child.getName(), child.getDescription(),
							javascriptType(child), child.isRequired());
				}
				body.put("properties", bodyProps);
				if (!bodyRequired.isEmpty()) {
					body.put("required", bodyRequired);
				}
			} else {
				body.put("additionalProperties", true);
			}
			properties.put("body", body);
		}

		Map<String, Object> headers = new LinkedHashMap<>();
		headers.put("type", "object");
		headers.put("description", "可选请求头（放入脚本 header 上下文；MVP 仅合并进 context）");
		headers.put("additionalProperties", true);
		properties.put("headers", headers);

		schema.put("properties", properties);
		if (!required.isEmpty()) {
			schema.put("required", required);
		}
		schema.put("additionalProperties", true);
		return schema;
	}

	private static void addProperty(Map<String, Object> properties, List<String> required,
									String name, String description, String type, boolean isRequired) {
		if (StringUtils.isBlank(name) || properties.containsKey(name)) {
			return;
		}
		Map<String, Object> prop = new LinkedHashMap<>();
		prop.put("type", StringUtils.defaultIfBlank(type, "string"));
		if (StringUtils.isNotBlank(description)) {
			prop.put("description", description);
		}
		properties.put(name, prop);
		if (isRequired) {
			required.add(name);
		}
	}

	private static String javascriptType(BaseDefinition definition) {
		if (definition == null || definition.getDataType() == null) {
			return "string";
		}
		return StringUtils.defaultIfBlank(definition.getDataType().getJavascriptType(), "string");
	}

	private static <T> List<T> safeList(List<T> list) {
		return list == null ? Collections.emptyList() : list;
	}

	private static Set<String> normalizeMethods(List<String> methods) {
		if (methods == null || methods.isEmpty()) {
			return Collections.emptySet();
		}
		Set<String> set = new LinkedHashSet<>();
		for (String method : methods) {
			if (StringUtils.isNotBlank(method)) {
				set.add(method.trim().toUpperCase(Locale.ROOT));
			}
		}
		return set;
	}

	private static String normalizePath(String path) {
		String p = PathUtils.replaceSlash("/" + Objects.toString(path, ""));
		if (p.length() > 1 && p.endsWith("/")) {
			p = p.substring(0, p.length() - 1);
		}
		return p;
	}

	/**
	 * 保留 apiPrefix 供诊断；调用路径已去掉 Magic API 前缀。
	 */
	public String getApiPrefix() {
		return apiPrefix;
	}
}
