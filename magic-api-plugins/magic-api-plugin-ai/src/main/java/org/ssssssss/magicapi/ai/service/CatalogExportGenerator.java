package org.ssssssss.magicapi.ai.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Pure catalog → Markdown / Swagger 2.0 OpenAPI / LLM context-pack renderers.
 * Shape mirrors magic-api-plugin-swagger / springdoc {@code SwaggerProvider} path docs
 * without requiring those plugins on the classpath.
 */
public final class CatalogExportGenerator {

	private CatalogExportGenerator() {
	}

	public static final class Param {
		public final String name;
		public final String in;
		public final String type;
		public final String description;
		public final boolean required;
		public final Object example;

		public Param(String name, String in, String type, String description, boolean required, Object example) {
			this.name = name;
			this.in = in;
			this.type = type == null || type.isEmpty() ? "string" : type;
			this.description = description == null ? "" : description;
			this.required = required;
			this.example = example;
		}
	}

	public static final class Endpoint {
		public final String id;
		public final String name;
		public final String method;
		public final String path;
		public final String groupName;
		public final String groupPath;
		public final String description;
		public final List<Param> parameters;
		public final String requestBody;
		public final String responseBody;

		public Endpoint(String id, String name, String method, String path, String groupName, String groupPath,
						String description, List<Param> parameters, String requestBody, String responseBody) {
			this.id = id == null ? "" : id;
			this.name = name == null ? "" : name;
			this.method = method == null || method.isEmpty() ? "GET" : method.toUpperCase(Locale.ROOT);
			this.path = path == null || path.isEmpty() ? "/" : path;
			this.groupName = groupName == null || groupName.isEmpty() ? "default" : groupName;
			this.groupPath = groupPath == null ? "" : groupPath;
			this.description = description == null ? "" : description;
			this.parameters = parameters == null ? Collections.emptyList() : parameters;
			this.requestBody = requestBody;
			this.responseBody = responseBody;
		}
	}

	public static String toMarkdown(String title, List<Endpoint> endpoints) {
		String heading = blankToDefault(title, "Magic API Catalog");
		StringBuilder md = new StringBuilder();
		md.append("# ").append(heading).append('\n').append('\n');
		md.append("Total APIs: ").append(endpoints == null ? 0 : endpoints.size()).append('\n').append('\n');
		if (endpoints == null || endpoints.isEmpty()) {
			md.append("_No APIs matched._\n");
			return md.toString();
		}
		Map<String, List<Endpoint>> byGroup = groupBy(endpoints);
		for (Map.Entry<String, List<Endpoint>> entry : byGroup.entrySet()) {
			md.append("## ").append(entry.getKey()).append('\n').append('\n');
			for (Endpoint ep : entry.getValue()) {
				md.append("### ").append(ep.method).append(' ').append(ep.path).append('\n').append('\n');
				md.append("- **Name**: ").append(escapeMd(ep.name)).append('\n');
				if (!ep.description.isEmpty()) {
					md.append("- **Description**: ").append(escapeMd(ep.description)).append('\n');
				}
				if (!ep.groupPath.isEmpty()) {
					md.append("- **Group path**: `").append(ep.groupPath).append("`\n");
				}
				if (!ep.parameters.isEmpty()) {
					md.append('\n').append("| Name | In | Type | Required | Description |\n");
					md.append("| --- | --- | --- | --- | --- |\n");
					for (Param p : ep.parameters) {
						md.append("| ").append(escapeMd(p.name))
								.append(" | ").append(p.in)
								.append(" | ").append(p.type)
								.append(" | ").append(p.required ? "yes" : "no")
								.append(" | ").append(escapeMd(p.description))
								.append(" |\n");
					}
				}
				if (notBlank(ep.requestBody)) {
					md.append('\n').append("**Request body example**\n\n```json\n")
							.append(ep.requestBody.trim()).append("\n```\n");
				}
				if (notBlank(ep.responseBody)) {
					md.append('\n').append("**Response example**\n\n```json\n")
							.append(ep.responseBody.trim()).append("\n```\n");
				}
				md.append('\n');
			}
		}
		return md.toString();
	}

	/**
	 * Swagger 2.0 document (compatible with springdoc/swagger-ui urls used by magic-api plugins).
	 */
	public static Map<String, Object> toOpenApi(String title, String basePath, List<Endpoint> endpoints) {
		Map<String, Object> doc = new LinkedHashMap<>();
		doc.put("swagger", "2.0");
		Map<String, Object> info = new LinkedHashMap<>();
		info.put("title", blankToDefault(title, "Magic API Catalog"));
		info.put("version", "1.0");
		info.put("description", "Batch export of Magic API interfaces for frontend / LLM context.");
		doc.put("info", info);
		doc.put("basePath", blankToDefault(basePath, "/"));
		Set<String> tagNames = new LinkedHashSet<>();
		Map<String, Map<String, Object>> paths = new TreeMap<>();
		if (endpoints != null) {
			for (Endpoint ep : endpoints) {
				tagNames.add(ep.groupName);
				Map<String, Object> pathItem = paths.computeIfAbsent(ep.path, k -> new LinkedHashMap<>());
				Map<String, Object> operation = new LinkedHashMap<>();
				operation.put("operationId", blankToDefault(ep.id, ep.method + "_" + sanitizeOp(ep.path)));
				operation.put("summary", ep.name);
				operation.put("description", ep.description.isEmpty() ? ep.name : ep.description);
				operation.put("tags", Collections.singletonList(ep.groupName));
				List<Map<String, Object>> parameters = new ArrayList<>();
				boolean hasBody = false;
				for (Param p : ep.parameters) {
					if ("body".equalsIgnoreCase(p.in)) {
						hasBody = true;
					}
					parameters.add(parameterMap(p));
				}
				if (!hasBody && notBlank(ep.requestBody)) {
					Param body = new Param("body", "body", "object", "request body", false, ep.requestBody);
					parameters.add(parameterMap(body));
					hasBody = true;
				}
				operation.put("parameters", parameters);
				operation.put("consumes", Collections.singletonList(hasBody ? "application/json" : "*/*"));
				operation.put("produces", Collections.singletonList("application/json"));
				Map<String, Object> responses = new LinkedHashMap<>();
				Map<String, Object> ok = new LinkedHashMap<>();
				ok.put("description", "OK");
				if (notBlank(ep.responseBody)) {
					ok.put("schema", schemaFromExample(ep.responseBody));
				}
				responses.put("200", ok);
				operation.put("responses", responses);
				pathItem.put(ep.method.toLowerCase(Locale.ROOT), operation);
			}
		}
		List<Map<String, String>> tags = new ArrayList<>();
		for (String tag : tagNames) {
			Map<String, String> t = new LinkedHashMap<>();
			t.put("name", tag);
			tags.add(t);
		}
		doc.put("tags", tags);
		doc.put("paths", paths);
		doc.put("definitions", Collections.emptyMap());
		return doc;
	}

	/**
	 * Compact Markdown intended to paste into LLM / Cursor chat as API context.
	 */
	public static String toContextPack(String title, List<Endpoint> endpoints) {
		String heading = blankToDefault(title, "Magic API Context Pack");
		StringBuilder md = new StringBuilder();
		md.append("# ").append(heading).append('\n').append('\n');
		md.append("Use this catalog as ground truth for Magic API HTTP endpoints. ")
				.append("Prefer existing paths/methods/params; do not invent undocumented routes.\n\n");
		md.append("Total: ").append(endpoints == null ? 0 : endpoints.size()).append(" endpoints.\n\n");
		if (endpoints == null || endpoints.isEmpty()) {
			md.append("_Empty catalog._\n");
			return md.toString();
		}
		Map<String, List<Endpoint>> byGroup = groupBy(endpoints);
		for (Map.Entry<String, List<Endpoint>> entry : byGroup.entrySet()) {
			md.append("## ").append(entry.getKey()).append('\n');
			for (Endpoint ep : entry.getValue()) {
				md.append("- `").append(ep.method).append(' ').append(ep.path).append("` — ")
						.append(ep.name.isEmpty() ? "(unnamed)" : ep.name);
				List<String> bits = new ArrayList<>();
				for (Param p : ep.parameters) {
					bits.add(p.in + ":" + p.name + (p.required ? "*" : ""));
				}
				if (!bits.isEmpty()) {
					md.append(" (").append(String.join(", ", bits)).append(')');
				}
				if (!ep.description.isEmpty()) {
					md.append(" — ").append(oneLine(ep.description));
				}
				md.append('\n');
			}
			md.append('\n');
		}
		return md.toString();
	}

	private static Map<String, Object> parameterMap(Param p) {
		Map<String, Object> parameter = new LinkedHashMap<>();
		parameter.put("name", p.name);
		parameter.put("in", p.in);
		parameter.put("required", p.required);
		parameter.put("description", p.description);
		if ("body".equalsIgnoreCase(p.in)) {
			Map<String, Object> schema = new LinkedHashMap<>();
			schema.put("type", p.type);
			if (p.example != null) {
				schema.put("example", p.example);
			}
			parameter.put("schema", schema);
		} else {
			parameter.put("type", p.type);
			if (p.example != null) {
				parameter.put("x-example", p.example);
			}
		}
		return parameter;
	}

	private static Map<String, Object> schemaFromExample(String raw) {
		Map<String, Object> schema = new LinkedHashMap<>();
		String trimmed = raw.trim();
		if (trimmed.startsWith("[")) {
			schema.put("type", "array");
		} else if (trimmed.startsWith("{")) {
			schema.put("type", "object");
		} else {
			schema.put("type", "string");
		}
		schema.put("example", raw);
		return schema;
	}

	private static Map<String, List<Endpoint>> groupBy(List<Endpoint> endpoints) {
		Map<String, List<Endpoint>> byGroup = new LinkedHashMap<>();
		for (Endpoint ep : endpoints) {
			byGroup.computeIfAbsent(ep.groupName, k -> new ArrayList<>()).add(ep);
		}
		return byGroup;
	}

	private static String sanitizeOp(String path) {
		return path.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_|_$", "");
	}

	private static String escapeMd(String value) {
		return value == null ? "" : value.replace("|", "\\|").replace("\n", " ");
	}

	private static String oneLine(String value) {
		return value.replace('\n', ' ').replaceAll("\\s+", " ").trim();
	}

	private static boolean notBlank(String value) {
		return value != null && !value.trim().isEmpty();
	}

	private static String blankToDefault(String value, String fallback) {
		return notBlank(value) ? value.trim() : fallback;
	}

	static String normalizePath(String prefix, String groupPath, String apiPath) {
		String joined = "/" + Objects.toString(prefix, "") + "/"
				+ Objects.toString(groupPath, "") + "/"
				+ Objects.toString(apiPath, "");
		return joined.replaceAll("/+", "/");
	}
}
