package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatasourceSchemaServiceTest {

	@Test
	void filterTablesKeepsAllWhenListsEmpty() {
		List<Map<String, Object>> tables = tables("orders", "audit_log");
		List<Map<String, Object>> filtered = DatasourceSchemaService.filterTables(tables, new MagicAiProperties.SchemaConfig());
		assertEquals(2, filtered.size());
	}

	@Test
	void filterTablesIncludeOnly() {
		MagicAiProperties.SchemaConfig config = new MagicAiProperties.SchemaConfig();
		config.setIncludeTables(Collections.singletonList("Orders"));
		List<Map<String, Object>> filtered = DatasourceSchemaService.filterTables(
				tables("orders", "audit_log", "order_item"), config);
		assertEquals(1, filtered.size());
		assertEquals("orders", filtered.get(0).get("name"));
	}

	@Test
	void filterTablesExcludeAfterInclude() {
		MagicAiProperties.SchemaConfig config = new MagicAiProperties.SchemaConfig();
		config.setIncludeTables(Arrays.asList("orders", "audit_log"));
		config.setExcludeTables(Collections.singletonList("audit_log"));
		List<Map<String, Object>> filtered = DatasourceSchemaService.filterTables(
				tables("orders", "audit_log", "users"), config);
		assertEquals(1, filtered.size());
		assertEquals("orders", filtered.get(0).get("name"));
	}

	@Test
	void schemaDefaultsDisableRedisKeySample() {
		MagicAiProperties props = new MagicAiProperties();
		assertFalse(props.getSchema().isRedisKeySample());
		assertEquals(20, props.getSchema().getRedisKeySampleLimit());
		assertTrue(props.getSchema().getIncludeTables().isEmpty());
		assertTrue(props.getSchema().getExcludeTables().isEmpty());
	}

	private static List<Map<String, Object>> tables(String... names) {
		List<Map<String, Object>> tables = new ArrayList<>();
		for (String name : names) {
			Map<String, Object> table = new LinkedHashMap<>();
			table.put("name", name);
			table.put("columns", new ArrayList<>());
			tables.add(table);
		}
		return tables;
	}
}
