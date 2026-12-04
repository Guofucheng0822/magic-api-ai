package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrudDraftGeneratorTest {

	@Test
	void generatesFourDraftsWithoutDeleteByDefault() {
		List<Map<String, Object>> drafts = CrudDraftGenerator.generateForTable("default", sampleTable(), false);
		assertEquals(4, drafts.size());
		assertEquals("list", drafts.get(0).get("operation"));
		assertEquals("get", drafts.get(1).get("operation"));
		assertEquals("create", drafts.get(2).get("operation"));
		assertEquals("update", drafts.get(3).get("operation"));
	}

	@Test
	void includeDeleteAddsFifthDraft() {
		List<Map<String, Object>> drafts = CrudDraftGenerator.generateForTable("", sampleTable(), true);
		assertEquals(5, drafts.size());
		assertEquals("delete", drafts.get(4).get("operation"));
		assertEquals("DELETE", drafts.get(4).get("method"));
	}

	@Test
	void usesNamedDatasourcePrefix() {
		List<Map<String, Object>> drafts = CrudDraftGenerator.generateForTable("slave", sampleTable(), false);
		String listScript = String.valueOf(drafts.get(0).get("script"));
		assertTrue(listScript.startsWith("return db.slave.page("));
		String createScript = String.valueOf(drafts.get(2).get("script"));
		assertTrue(createScript.contains("db.slave.table('user')"));
	}

	@Test
	void listScriptUsesPageAndStringFilters() {
		String script = String.valueOf(CrudDraftGenerator.generateForTable(null, sampleTable(), false).get(0).get("script"));
		assertTrue(script.contains("db.page("));
		assertTrue(script.contains("name like concat('%',#{name},'%')"));
		assertTrue(script.contains("order by create_time desc"));
		assertFalse(script.contains("password"));
	}

	@Test
	void detectsTableIdPrimaryKey() {
		Map<String, Object> table = table("orders",
				column("order_id", "bigint"),
				column("title", "varchar"));
		List<Map<String, Object>> drafts = CrudDraftGenerator.generateForTable(null, table, false);
		String getScript = String.valueOf(drafts.get(1).get("script"));
		assertTrue(getScript.contains("where order_id = #{order_id}"));
	}

	@Test
	void msBytesContainHeaderSeparatorAndScript() {
		Map<String, Object> draft = CrudDraftGenerator.generateForTable(null, sampleTable(), false).get(1);
		String content = new String(CrudDraftGenerator.toMsBytes(draft), StandardCharsets.UTF_8);
		assertTrue(content.contains("\"name\":\"getUser\""));
		assertTrue(content.contains("\r\n================================\r\n"));
		assertTrue(content.contains("selectOne"));
		assertEquals("user/getUser.ms", CrudDraftGenerator.fileNameFor(draft));
	}

	@Test
	void skipsUnsafeTableNames() {
		Map<String, Object> table = new LinkedHashMap<>();
		table.put("name", "user;drop");
		table.put("columns", List.of(column("id", "int")));
		assertTrue(CrudDraftGenerator.generateForTable(null, table, false).isEmpty());
	}

	private static Map<String, Object> sampleTable() {
		return table("user",
				column("id", "bigint"),
				column("name", "varchar"),
				column("password", "varchar"),
				column("status", "int"),
				column("create_time", "datetime"));
	}

	@SafeVarargs
	private static Map<String, Object> table(String name, Map<String, String>... columns) {
		Map<String, Object> table = new LinkedHashMap<>();
		table.put("name", name);
		List<Map<String, String>> list = new ArrayList<>();
		for (Map<String, String> column : columns) {
			list.add(column);
		}
		table.put("columns", list);
		return table;
	}

	private static Map<String, String> column(String name, String type) {
		Map<String, String> column = new LinkedHashMap<>();
		column.put("name", name);
		column.put("type", type);
		return column;
	}
}
