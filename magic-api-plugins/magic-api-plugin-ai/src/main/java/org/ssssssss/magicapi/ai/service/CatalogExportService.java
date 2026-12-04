package org.ssssssss.magicapi.ai.service;

import org.springframework.stereotype.Component;
import org.ssssssss.magicapi.ai.service.CatalogExportGenerator.Endpoint;
import org.ssssssss.magicapi.ai.service.CatalogExportGenerator.Param;
import org.ssssssss.magicapi.core.config.Constants;
import org.ssssssss.magicapi.core.config.MagicConfiguration;
import org.ssssssss.magicapi.core.model.ApiInfo;
import org.ssssssss.magicapi.core.model.BaseDefinition;
import org.ssssssss.magicapi.core.model.DataType;
import org.ssssssss.magicapi.core.model.Header;
import org.ssssssss.magicapi.core.model.MagicEntity;
import org.ssssssss.magicapi.core.model.Parameter;
import org.ssssssss.magicapi.core.model.Path;
import org.ssssssss.magicapi.core.service.MagicDynamicRegistry;
import org.ssssssss.magicapi.core.service.MagicResourceService;
import org.ssssssss.magicapi.core.service.impl.RequestMagicDynamicRegistry;
import org.ssssssss.magicapi.utils.JsonUtils;
import org.ssssssss.magicapi.utils.PathUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Batch catalog export (Markdown / OpenAPI Swagger 2.0 / LLM context pack).
 * Prefers {@link RequestMagicDynamicRegistry#mappings()} (same source as swagger/springdoc),
 * falls back to {@link MagicResourceService#files(String) files("api")}.
 */
@Component
public class CatalogExportService {

	private static CatalogExportService instance;

	public CatalogExportService() {
		instance = this;
	}

	public static CatalogExportService get() {
		if (instance == null) {
			throw new IllegalStateException("目录导出服务未就绪");
		}
		return instance;
	}

	/**
	 * JSON preview: counts + markdown + openapi + context strings.
	 */
	public Map<String, Object> preview(MagicConfiguration configuration, Map<String, Object> body) {
		ExportBundle bundle = build(configuration, body);
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("title", bundle.title);
		result.put("apiCount", bundle.endpoints.size());
		result.put("groups", bundle.groups);
		result.put("markdown", bundle.markdown);
		result.put("openapi", bundle.openapi);
		result.put("context", bundle.context);
		result.put("hint", "下载：POST /ai/catalog/markdown|openapi|context-pack（需 DOWNLOAD）");
		return result;
	}

	public byte[] markdownBytes(MagicConfiguration configuration, Map<String, Object> body) {
		return build(configuration, body).markdown.getBytes(StandardCharsets.UTF_8);
	}

	public byte[] openApiBytes(MagicConfiguration configuration, Map<String, Object> body) {
		String json = JsonUtils.toJsonString(build(configuration, body).openapi);
		if (json == null) {
			json = "{}";
		}
		return json.getBytes(StandardCharsets.UTF_8);
	}

	public byte[] contextPackZip(MagicConfiguration configuration, Map<String, Object> body) throws IOException {
		ExportBundle bundle = build(configuration, body);
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
			write(zip, "README.md", readme(bundle));
			write(zip, "catalog.md", bundle.markdown);
			write(zip, "context.md", bundle.context);
			String openapiJson = JsonUtils.toJsonString(bundle.openapi);
			write(zip, "openapi.json", openapiJson == null ? "{}" : openapiJson);
		}
		return buffer.toByteArray();
	}

	private ExportBundle build(MagicConfiguration configuration, Map<String, Object> body) {
		String title = text(body == null ? null : body.get("title"));
		if (title == null) {
			title = "Magic API Catalog";
		}
		String prefix = text(body == null ? null : body.get("prefix"));
		if (prefix == null) {
			prefix = "";
		}
		String basePath = text(body == null ? null : body.get("basePath"));
		if (basePath == null) {
			basePath = "/";
		}
		List<String> groupFilters = stringList(body == null ? null : body.get("groups"));
		groupFilters.addAll(stringList(body == null ? null : body.get("groupIds")));
		boolean includeExamples = bool(body == null ? null : body.get("includeExamples"), true);

		MagicResourceService resources = MagicConfiguration.getMagicResourceService();
		if (resources == null) {
			throw new IllegalStateException("资源服务未就绪");
		}
		List<Endpoint> endpoints = loadEndpoints(configuration, resources, prefix, groupFilters, includeExamples);
		String markdown = CatalogExportGenerator.toMarkdown(title, endpoints);
		Map<String, Object> openapi = CatalogExportGenerator.toOpenApi(title, basePath, endpoints);
		String context = CatalogExportGenerator.toContextPack(title + " — Context Pack", endpoints);
		Set<String> groups = new LinkedHashSet<>();
		for (Endpoint ep : endpoints) {
			groups.add(ep.groupName);
		}
		return new ExportBundle(title, endpoints, new ArrayList<>(groups), markdown, openapi, context);
	}

	private List<Endpoint> loadEndpoints(MagicConfiguration configuration, MagicResourceService resources,
										 String prefix, List<String> groupFilters, boolean includeExamples) {
		List<ApiInfo> apis = collectApis(configuration, resources);
		List<Endpoint> endpoints = new ArrayList<>();
		for (ApiInfo info : apis) {
			if (info == null) {
				continue;
			}
			String groupName = safeGroupName(resources, info.getGroupId());
			String groupPath = safeGroupPath(resources, info.getGroupId());
			if (!matchesGroup(groupFilters, info.getGroupId(), groupName, groupPath)) {
				continue;
			}
			String requestPath = PathUtils.replaceSlash(
					CatalogExportGenerator.normalizePath(prefix, groupPath, info.getPath()));
			List<Param> params = new ArrayList<>();
			if (info.getParameters() != null) {
				for (Parameter p : info.getParameters()) {
					params.add(toParam(p, Constants.VAR_NAME_QUERY));
				}
			}
			if (info.getHeaders() != null) {
				for (Header h : info.getHeaders()) {
					params.add(toParam(h, Constants.VAR_NAME_HEADER));
				}
			}
			List<Path> paths = new ArrayList<>();
			if (info.getPaths() != null) {
				paths.addAll(info.getPaths());
			}
			try {
				resources.getGroupsByFileId(info.getId()).stream()
						.flatMap(g -> g.getPaths().stream())
						.filter(p -> !paths.contains(p))
						.forEach(paths::add);
			} catch (Exception ignored) {
				// optional group path variables
			}
			for (Path p : paths) {
				params.add(toParam(p, Constants.VAR_NAME_PATH_VARIABLE));
			}
			endpoints.add(new Endpoint(
					info.getId(),
					info.getName(),
					info.getMethod(),
					requestPath,
					groupName,
					groupPath,
					info.getDescription(),
					params,
					includeExamples ? info.getRequestBody() : null,
					includeExamples ? info.getResponseBody() : null
			));
		}
		endpoints.sort((a, b) -> {
			int g = a.groupName.compareToIgnoreCase(b.groupName);
			if (g != 0) {
				return g;
			}
			int p = a.path.compareToIgnoreCase(b.path);
			if (p != 0) {
				return p;
			}
			return a.method.compareTo(b.method);
		});
		return endpoints;
	}

	private List<ApiInfo> collectApis(MagicConfiguration configuration, MagicResourceService resources) {
		if (configuration != null && configuration.getMagicDynamicRegistries() != null) {
			for (MagicDynamicRegistry<? extends MagicEntity> registry : configuration.getMagicDynamicRegistries()) {
				if (registry instanceof RequestMagicDynamicRegistry) {
					List<ApiInfo> mapped = ((RequestMagicDynamicRegistry) registry).mappings();
					if (mapped != null && !mapped.isEmpty()) {
						// mappings() may duplicate id + mappingKey entries; prefer unique by id
						Map<String, ApiInfo> unique = new LinkedHashMap<>();
						for (ApiInfo info : mapped) {
							if (info != null && info.getId() != null) {
								unique.putIfAbsent(info.getId(), info);
							}
						}
						if (!unique.isEmpty()) {
							return new ArrayList<>(unique.values());
						}
					}
				}
			}
		}
		List<ApiInfo> files = resources.files("api");
		return files == null ? Collections.emptyList() : files;
	}

	private static Param toParam(BaseDefinition def, String in) {
		String type = "string";
		DataType dataType = def.getDataType();
		if (dataType != null && dataType.getJavascriptType() != null) {
			type = dataType.getJavascriptType();
		}
		return new Param(def.getName(), in, type, def.getDescription(), def.isRequired(), def.getValue());
	}

	private static String safeGroupName(MagicResourceService resources, String groupId) {
		try {
			String name = resources.getGroupName(groupId);
			return name == null || name.isEmpty() ? "default" : name.replace("/", "-");
		} catch (Exception e) {
			return "default";
		}
	}

	private static String safeGroupPath(MagicResourceService resources, String groupId) {
		try {
			return Objects.toString(resources.getGroupPath(groupId), "");
		} catch (Exception e) {
			return "";
		}
	}

	private static boolean matchesGroup(List<String> filters, String groupId, String groupName, String groupPath) {
		if (filters == null || filters.isEmpty()) {
			return true;
		}
		for (String raw : filters) {
			if (raw == null || raw.trim().isEmpty()) {
				continue;
			}
			String f = raw.trim();
			if (equalsIgnore(f, groupId) || equalsIgnore(f, groupName) || equalsIgnore(f, groupPath)) {
				return true;
			}
			if (groupName != null && groupName.toLowerCase(Locale.ROOT).contains(f.toLowerCase(Locale.ROOT))) {
				return true;
			}
			if (groupPath != null && groupPath.toLowerCase(Locale.ROOT).contains(f.toLowerCase(Locale.ROOT))) {
				return true;
			}
		}
		return false;
	}

	private static boolean equalsIgnore(String a, String b) {
		return a != null && b != null && a.equalsIgnoreCase(b);
	}

	private static void write(ZipOutputStream zip, String name, String content) throws IOException {
		zip.putNextEntry(new ZipEntry(name));
		zip.write(content.getBytes(StandardCharsets.UTF_8));
		zip.closeEntry();
	}

	private static String readme(ExportBundle bundle) {
		return "Magic API catalog export (upstream #127 / AI context pack)\n\n"
				+ "Files:\n"
				+ "- catalog.md — full Markdown catalog (" + bundle.endpoints.size() + " APIs)\n"
				+ "- openapi.json — Swagger 2.0 OpenAPI document (same flavor as magic-api swagger/springdoc)\n"
				+ "- context.md — compact LLM / Cursor chat context\n\n"
				+ "Title: " + bundle.title + "\n"
				+ "Groups: " + bundle.groups + "\n\n"
				+ "Paste context.md into an LLM chat, or point codegen tools at openapi.json.\n";
	}

	private static String text(Object value) {
		if (value == null) {
			return null;
		}
		String s = String.valueOf(value).trim();
		return s.isEmpty() ? null : s;
	}

	private static List<String> stringList(Object value) {
		List<String> out = new ArrayList<>();
		if (value == null) {
			return out;
		}
		if (value instanceof List) {
			for (Object item : (List<?>) value) {
				String t = text(item);
				if (t != null) {
					out.add(t);
				}
			}
			return out;
		}
		String single = text(value);
		if (single != null) {
			for (String part : single.split("[,;\\s]+")) {
				if (!part.isEmpty()) {
					out.add(part);
				}
			}
		}
		return out;
	}

	private static boolean bool(Object value, boolean fallback) {
		if (value == null) {
			return fallback;
		}
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		String s = String.valueOf(value).trim();
		if (s.isEmpty()) {
			return fallback;
		}
		return "true".equalsIgnoreCase(s) || "1".equals(s) || "yes".equalsIgnoreCase(s);
	}

	private static final class ExportBundle {
		final String title;
		final List<Endpoint> endpoints;
		final List<String> groups;
		final String markdown;
		final Map<String, Object> openapi;
		final String context;

		ExportBundle(String title, List<Endpoint> endpoints, List<String> groups,
					 String markdown, Map<String, Object> openapi, String context) {
			this.title = title;
			this.endpoints = endpoints;
			this.groups = groups;
			this.markdown = markdown;
			this.openapi = openapi;
			this.context = context;
		}
	}
}
