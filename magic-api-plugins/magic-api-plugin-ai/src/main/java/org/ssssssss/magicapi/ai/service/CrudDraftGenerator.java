package org.ssssssss.magicapi.ai.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Deterministic schema → Magic-script CRUD drafts (list/get/create/update[/delete]).
 * No LLM call: templates follow base-prompt / skill-db-* conventions so drafts are reviewable
 * and IDE-friendly (.ms) without auto-publishing.
 */
public final class CrudDraftGenerator {

	private static final Pattern SAFE_IDENT = Pattern.compile("[A-Za-z_][\\w]*");

	private static final int MAX_FILTER_COLUMNS = 3;

	private CrudDraftGenerator() {
	}

	/**
	 * Build drafts for one table.
	 *
	 * @param datasourceKey empty or {@code default} → {@code db.*}; otherwise {@code db.key.*}
	 * @param includeDelete when false (default), skip DELETE endpoint
	 */
	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> generateForTable(String datasourceKey,
															 Map<String, Object> table,
															 boolean includeDelete) {
		if (table == null) {
			return new ArrayList<>();
		}
		String tableName = text(table.get("name"));
		if (tableName == null || !SAFE_IDENT.matcher(tableName).matches()) {
			return new ArrayList<>();
		}
		List<Map<String, String>> columns = normalizeColumns(table.get("columns"));
		if (columns.isEmpty()) {
			return new ArrayList<>();
		}
		String db = dbPrefix(datasourceKey);
		String pk = detectPrimaryKey(tableName, columns);
		List<String> filters = filterColumns(pk, columns);
		String orderColumn = orderColumn(pk, columns);
		String entity = camel(tableName);
		String pathBase = "/" + tableName;

		List<Map<String, Object>> drafts = new ArrayList<>();
		drafts.add(draft(tableName, "list", "list" + capitalize(entity), pathBase + "/list", "GET",
				filters,
				listScript(db, tableName, filters, orderColumn),
				"分页列表 " + tableName));
		drafts.add(draft(tableName, "get", "get" + capitalize(entity), pathBase + "/get", "GET",
				singleton(pk),
				getScript(db, tableName, pk),
				"按主键查询 " + tableName));
		drafts.add(draft(tableName, "create", "create" + capitalize(entity), pathBase + "/create", "POST",
				new ArrayList<>(),
				createScript(db, tableName, pk, columns),
				"新增 " + tableName));
		drafts.add(draft(tableName, "update", "update" + capitalize(entity), pathBase + "/update", "PUT",
				singleton(pk),
				updateScript(db, tableName, pk),
				"更新 " + tableName));
		if (includeDelete) {
			drafts.add(draft(tableName, "delete", "delete" + capitalize(entity), pathBase + "/delete", "DELETE",
					singleton(pk),
					deleteScript(db, tableName, pk),
					"删除 " + tableName));
		}
		return drafts;
	}

	static String dbPrefix(String datasourceKey) {
		if (datasourceKey == null || datasourceKey.trim().isEmpty()
				|| "default".equalsIgnoreCase(datasourceKey.trim())) {
			return "db";
		}
		String key = datasourceKey.trim();
		if (!SAFE_IDENT.matcher(key).matches()) {
			return "db";
		}
		return "db." + key;
	}

	static String detectPrimaryKey(String tableName, List<Map<String, String>> columns) {
		for (Map<String, String> column : columns) {
			if ("id".equalsIgnoreCase(column.get("name"))) {
				return column.get("name");
			}
		}
		String candidate = tableName + "_id";
		for (Map<String, String> column : columns) {
			if (candidate.equalsIgnoreCase(column.get("name"))) {
				return column.get("name");
			}
		}
		return columns.get(0).get("name");
	}

	static List<String> filterColumns(String pk, List<Map<String, String>> columns) {
		List<String> filters = new ArrayList<>();
		for (Map<String, String> column : columns) {
			String name = column.get("name");
			if (name == null || name.equals(pk) || isSensitive(name) || !isStringType(column.get("type"))) {
				continue;
			}
			filters.add(name);
			if (filters.size() >= MAX_FILTER_COLUMNS) {
				break;
			}
		}
		return filters;
	}

	static String orderColumn(String pk, List<Map<String, String>> columns) {
		for (String preferred : new String[]{"create_time", "created_at", "create_at", "gmt_create", "updated_at", "update_time"}) {
			for (Map<String, String> column : columns) {
				if (preferred.equalsIgnoreCase(column.get("name"))) {
					return column.get("name");
				}
			}
		}
		return pk;
	}

	static String listScript(String db, String table, List<String> filters, String orderColumn) {
		StringBuilder sql = new StringBuilder();
		sql.append("return ").append(db).append(".page(\"\"\"\n");
		sql.append("    select * from ").append(table).append("\n");
		sql.append("    <where>\n");
		for (String filter : filters) {
			sql.append("        <if test=\"").append(filter).append(" != null and ").append(filter)
					.append(" != ''\">and ").append(filter).append(" like concat('%',#{")
					.append(filter).append("},'%')</if>\n");
		}
		sql.append("    </where>\n");
		sql.append("    order by ").append(orderColumn).append(" desc\n");
		sql.append("\"\"\")");
		return sql.toString();
	}

	static String getScript(String db, String table, String pk) {
		return "var row = " + db + ".selectOne('select * from " + table + " where " + pk + " = #{" + pk + "}')\n"
				+ "if (!row) {\n"
				+ "    exit 404, '记录不存在'\n"
				+ "}\n"
				+ "return row";
	}

	static String createScript(String db, String table, String pk, List<Map<String, String>> columns) {
		String required = firstRequiredNonPk(pk, columns);
		StringBuilder script = new StringBuilder();
		if (required != null) {
			script.append("if (body.").append(required).append(" == null || body.").append(required)
					.append(" == '') {\n");
			script.append("    exit 400, '").append(required).append("不能为空'\n");
			script.append("}\n");
		}
		// First slice: .primary(pk) without uuid(); edit drafts before SAVE if PK strategy differs.
		script.append("return ").append(db).append(".table('").append(table)
				.append("').primary('").append(pk).append("').insert(body)");
		return script.toString();
	}

	static String updateScript(String db, String table, String pk) {
		return "if (body == null || body." + pk + " == null) {\n"
				+ "    exit 400, '" + pk + "不能为空'\n"
				+ "}\n"
				+ "return " + db + ".table('" + table + "').primary('" + pk + "').update(body)";
	}

	static String deleteScript(String db, String table, String pk) {
		return "if (" + pk + " == null) {\n"
				+ "    exit 400, '" + pk + "不能为空'\n"
				+ "}\n"
				+ "return " + db + ".table('" + table + "').where().eq('" + pk + "', " + pk + ").delete()";
	}

	/**
	 * Serialize one draft as a Magic {@code .ms} resource (JSON header + script).
	 */
	public static byte[] toMsBytes(Map<String, Object> draft) {
		Map<String, Object> header = new LinkedHashMap<>();
		header.put("name", draft.get("name"));
		header.put("path", draft.get("path"));
		header.put("method", draft.get("method"));
		header.put("description", draft.get("description"));
		Object parameters = draft.get("parameters");
		if (parameters instanceof List) {
			List<Map<String, Object>> params = new ArrayList<>();
			for (Object item : (List<?>) parameters) {
				Map<String, Object> param = new LinkedHashMap<>();
				param.put("name", String.valueOf(item));
				param.put("required", true);
				param.put("dataType", "String");
				params.add(param);
			}
			header.put("parameters", params);
		}
		header.put("options", List.of(
				Map.of("name", AiProvenance.OPTION_AI_GENERATED, "value", "true"),
				Map.of("name", AiProvenance.OPTION_AI_SOURCE, "value", AiProvenance.SOURCE_VALUE),
				Map.of("name", "ai_draft", "value", "crud")
		));
		String json = toCompactJson(header);
		String script = text(draft.get("script"));
		String content = json + "\r\n================================\r\n" + (script == null ? "" : script);
		return content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
	}

	public static String fileNameFor(Map<String, Object> draft) {
		String table = text(draft.get("table"));
		String name = text(draft.get("name"));
		String safeTable = table == null ? "table" : table;
		String safeName = name == null ? "api" : name;
		return safeTable + "/" + safeName + ".ms";
	}

	private static Map<String, Object> draft(String table, String operation, String name, String path,
											 String method, List<String> parameters, String script,
											 String description) {
		Map<String, Object> draft = new LinkedHashMap<>();
		draft.put("table", table);
		draft.put("operation", operation);
		draft.put("name", name);
		draft.put("path", path);
		draft.put("method", method);
		draft.put("parameters", parameters);
		draft.put("script", script);
		draft.put("description", AiProvenance.DESCRIPTION_MARKER + " CRUD draft: " + description);
		draft.put("fileName", table + "/" + name + ".ms");
		return draft;
	}

	@SuppressWarnings("unchecked")
	private static List<Map<String, String>> normalizeColumns(Object raw) {
		List<Map<String, String>> columns = new ArrayList<>();
		if (!(raw instanceof List)) {
			return columns;
		}
		for (Object item : (List<?>) raw) {
			if (!(item instanceof Map)) {
				continue;
			}
			Map<?, ?> map = (Map<?, ?>) item;
			String name = text(map.get("name"));
			if (name == null || !SAFE_IDENT.matcher(name).matches()) {
				continue;
			}
			Map<String, String> column = new LinkedHashMap<>();
			column.put("name", name);
			column.put("type", text(map.get("type")) == null ? "" : text(map.get("type")));
			String comment = text(map.get("comment"));
			if (comment != null) {
				column.put("comment", comment);
			}
			columns.add(column);
		}
		return columns;
	}

	private static String firstRequiredNonPk(String pk, List<Map<String, String>> columns) {
		for (Map<String, String> column : columns) {
			String name = column.get("name");
			if (name.equals(pk) || isSensitive(name)) {
				continue;
			}
			if (isStringType(column.get("type"))) {
				return name;
			}
		}
		for (Map<String, String> column : columns) {
			String name = column.get("name");
			if (!name.equals(pk) && !isSensitive(name)) {
				return name;
			}
		}
		return null;
	}

	private static boolean isStringType(String type) {
		if (type == null) {
			return false;
		}
		String normalized = type.toLowerCase(Locale.ROOT);
		return normalized.contains("char") || normalized.contains("text") || normalized.contains("string")
				|| normalized.contains("clob") || normalized.contains("json");
	}

	private static boolean isSensitive(String name) {
		String lower = name.toLowerCase(Locale.ROOT);
		return lower.contains("password") || lower.contains("passwd") || lower.contains("secret")
				|| lower.contains("token") || lower.contains("salt");
	}

	private static List<String> singleton(String value) {
		List<String> list = new ArrayList<>();
		if (value != null) {
			list.add(value);
		}
		return list;
	}

	private static String camel(String table) {
		String[] parts = table.split("_");
		StringBuilder out = new StringBuilder();
		for (int i = 0; i < parts.length; i++) {
			String part = parts[i];
			if (part.isEmpty()) {
				continue;
			}
			if (i == 0) {
				out.append(part.toLowerCase(Locale.ROOT));
			} else {
				out.append(capitalize(part.toLowerCase(Locale.ROOT)));
			}
		}
		return out.length() == 0 ? table : out.toString();
	}

	private static String capitalize(String value) {
		if (value == null || value.isEmpty()) {
			return value;
		}
		return Character.toUpperCase(value.charAt(0)) + value.substring(1);
	}

	private static String text(Object value) {
		if (value == null) {
			return null;
		}
		String text = String.valueOf(value).trim();
		return text.isEmpty() || "null".equals(text) ? null : text;
	}

	/**
	 * Minimal JSON for .ms header without pulling Jackson into unit tests of pure generator logic.
	 */
	static String toCompactJson(Map<String, Object> map) {
		StringBuilder json = new StringBuilder();
		json.append('{');
		boolean first = true;
		for (Map.Entry<String, Object> entry : map.entrySet()) {
			if (!first) {
				json.append(',');
			}
			first = false;
			json.append('"').append(escape(entry.getKey())).append("\":");
			appendJsonValue(json, entry.getValue());
		}
		json.append('}');
		return json.toString();
	}

	@SuppressWarnings("unchecked")
	private static void appendJsonValue(StringBuilder json, Object value) {
		if (value == null) {
			json.append("null");
		} else if (value instanceof Number || value instanceof Boolean) {
			json.append(value);
		} else if (value instanceof Map) {
			json.append(toCompactJson((Map<String, Object>) value));
		} else if (value instanceof List) {
			json.append('[');
			boolean first = true;
			for (Object item : (List<?>) value) {
				if (!first) {
					json.append(',');
				}
				first = false;
				appendJsonValue(json, item);
			}
			json.append(']');
		} else {
			json.append('"').append(escape(String.valueOf(value))).append('"');
		}
	}

	private static String escape(String value) {
		return value.replace("\\", "\\\\").replace("\"", "\\\"");
	}
}
