package org.ssssssss.magicapi.ai.service;

import org.springframework.stereotype.Component;
import org.ssssssss.magicapi.core.config.MagicConfiguration;
import org.ssssssss.magicapi.core.service.MagicResourceService;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Schema → batch CRUD API drafts: generate / zip / optional SAVE publish.
 * Generation is deterministic (no LLM); DashScope/Qwen remains the preferred chat provider elsewhere.
 */
@Component
public class CrudDraftService {

	private static CrudDraftService instance;

	public CrudDraftService() {
		instance = this;
	}

	public static CrudDraftService get() {
		if (instance == null) {
			throw new IllegalStateException("CRUD 草稿服务未就绪");
		}
		return instance;
	}

	/**
	 * Build reviewable drafts from loaded schema. Does not persist APIs.
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> draft(Map<String, Object> body) {
		DatasourceSchemaService schemaService = DatasourceSchemaService.get();
		if (schemaService == null) {
			throw new IllegalStateException("表结构服务未就绪");
		}
		String datasource = text(body == null ? null : body.get("datasource"));
		boolean includeDelete = bool(body == null ? null : body.get("includeDelete"), false);
		List<String> requestedTables = stringList(body == null ? null : body.get("tables"));
		Map<String, Object> source = findSource(schemaService.describe(), datasource);
		if (source == null) {
			throw new IllegalArgumentException("未找到数据源" + (datasource == null ? "" : (" " + datasource)));
		}
		String sourceKey = String.valueOf(source.get("key"));
		List<Map<String, Object>> tables = (List<Map<String, Object>>) source.get("tables");
		if (tables == null || tables.isEmpty()) {
			throw new IllegalArgumentException("数据源没有可用的表");
		}
		List<Map<String, Object>> drafts = new ArrayList<>();
		List<String> matched = new ArrayList<>();
		for (Map<String, Object> table : tables) {
			String name = text(table.get("name"));
			if (name == null) {
				continue;
			}
			if (!requestedTables.isEmpty() && !containsIgnoreCase(requestedTables, name)) {
				continue;
			}
			matched.add(name);
			drafts.addAll(CrudDraftGenerator.generateForTable(sourceKey, table, includeDelete));
		}
		if (!requestedTables.isEmpty() && matched.isEmpty()) {
			throw new IllegalArgumentException("指定的表不在当前 schema 中: " + requestedTables);
		}
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("datasource", sourceKey);
		result.put("tables", matched);
		result.put("includeDelete", includeDelete);
		result.put("draftCount", drafts.size());
		result.put("published", false);
		result.put("hint", "草稿默认不发布；确认后可逐条 /ai/create，或 POST /ai/crud/publish（需 SAVE），或下载 .ms zip");
		result.put("drafts", drafts);
		return result;
	}

	/**
	 * Package drafts as a zip of {@code .ms} files for IDE / Cursor workflows.
	 */
	@SuppressWarnings("unchecked")
	public byte[] downloadZip(Map<String, Object> body) throws IOException {
		Map<String, Object> payload = draft(body);
		List<Map<String, Object>> drafts = (List<Map<String, Object>>) payload.get("drafts");
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		try (ZipOutputStream zip = new ZipOutputStream(buffer)) {
			for (Map<String, Object> item : drafts) {
				String entryName = CrudDraftGenerator.fileNameFor(item);
				zip.putNextEntry(new ZipEntry(entryName));
				zip.write(CrudDraftGenerator.toMsBytes(item));
				zip.closeEntry();
			}
			String readme = "Magic API CRUD drafts (not published).\n"
					+ "Datasource: " + payload.get("datasource") + "\n"
					+ "Tables: " + payload.get("tables") + "\n"
					+ "Import .ms files into the workbench or review scripts before SAVE.\n";
			zip.putNextEntry(new ZipEntry("README.txt"));
			zip.write(readme.getBytes(java.nio.charset.StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		return buffer.toByteArray();
	}

	/**
	 * Opt-in publish of selected drafts via {@link ApiCreateService} (caller must have SAVE).
	 * When {@code magic-api.ai.lock-after-publish=true}, locks the target group once after
	 * the batch (not per draft) so mid-batch creates are not blocked by an early lock.
	 */
	@SuppressWarnings("unchecked")
	public Map<String, Object> publish(Map<String, Object> body) {
		Object raw = body == null ? null : body.get("drafts");
		if (!(raw instanceof List) || ((List<?>) raw).isEmpty()) {
			throw new IllegalArgumentException("drafts 不能为空");
		}
		ApiCreateService createService = ApiCreateService.get();
		List<Map<String, String>> created = new ArrayList<>();
		List<String> errors = new ArrayList<>();
		for (Object item : (List<?>) raw) {
			if (!(item instanceof Map)) {
				errors.add("非法草稿项");
				continue;
			}
			Map<String, Object> draft = new LinkedHashMap<>((Map<String, Object>) item);
			if (body.get("provider") != null) {
				draft.putIfAbsent("provider", body.get("provider"));
			}
			if (body.get("model") != null) {
				draft.putIfAbsent("model", body.get("model"));
			}
			try {
				// Defer lock until after the whole batch.
				created.add(createService.create(draft, false));
			} catch (RuntimeException e) {
				String name = text(draft.get("name"));
				errors.add((name == null ? "?" : name) + ": " + e.getMessage());
			}
		}
		boolean groupLocked = false;
		if (!created.isEmpty()) {
			String groupId = created.get(0).get("groupId");
			MagicResourceService resourceService = MagicConfiguration.getMagicResourceService();
			groupLocked = createService.lockPublishedGroup(resourceService, groupId);
			String lockedFlag = String.valueOf(groupLocked);
			for (Map<String, String> item : created) {
				item.put("groupLocked", lockedFlag);
			}
		}
		Map<String, Object> result = new LinkedHashMap<>();
		result.put("published", true);
		result.put("createdCount", created.size());
		result.put("created", created);
		result.put("errors", errors);
		result.put("groupLocked", groupLocked);
		return result;
	}

	@SuppressWarnings("unchecked")
	private static Map<String, Object> findSource(List<Map<String, Object>> sources, String datasource) {
		if (sources == null || sources.isEmpty()) {
			return null;
		}
		if (datasource == null || datasource.isEmpty() || "default".equalsIgnoreCase(datasource)) {
			for (Map<String, Object> source : sources) {
				if ("jdbc".equals(source.get("kind")) || source.get("tables") instanceof List) {
					Object tables = source.get("tables");
					if (tables instanceof List && !((List<?>) tables).isEmpty()) {
						return source;
					}
				}
			}
			for (Map<String, Object> source : sources) {
				if (!"redis".equals(source.get("kind"))) {
					return source;
				}
			}
			return null;
		}
		for (Map<String, Object> source : sources) {
			if (datasource.equalsIgnoreCase(String.valueOf(source.get("key")))) {
				return source;
			}
		}
		return null;
	}

	private static boolean containsIgnoreCase(List<String> names, String name) {
		for (String item : names) {
			if (item != null && item.equalsIgnoreCase(name)) {
				return true;
			}
		}
		return false;
	}

	private static List<String> stringList(Object raw) {
		List<String> values = new ArrayList<>();
		if (raw instanceof List) {
			for (Object item : (List<?>) raw) {
				String text = text(item);
				if (text != null) {
					values.add(text);
				}
			}
		} else {
			String text = text(raw);
			if (text != null) {
				for (String part : text.split("[,，\\s]+")) {
					String trimmed = part.trim();
					if (!trimmed.isEmpty()) {
						values.add(trimmed);
					}
				}
			}
		}
		return values;
	}

	private static boolean bool(Object value, boolean defaultValue) {
		if (value == null) {
			return defaultValue;
		}
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		String text = String.valueOf(value).trim().toLowerCase(Locale.ROOT);
		if ("true".equals(text) || "1".equals(text) || "yes".equals(text)) {
			return true;
		}
		if ("false".equals(text) || "0".equals(text) || "no".equals(text)) {
			return false;
		}
		return defaultValue;
	}

	private static String text(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		return text.isEmpty() || "null".equals(text) ? null : text;
	}
}
