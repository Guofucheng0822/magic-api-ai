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

	@Test
	void formatCatalogIncludesTablesAndColumns() {
		List<Map<String, Object>> sources = new ArrayList<>();
		Map<String, Object> source = new LinkedHashMap<>();
		source.put("key", "master");
		source.put("kind", "jdbc");
		source.put("usage", "db.select");
		List<Map<String, Object>> tableList = tables("orders");
		Map<String, String> column = new LinkedHashMap<>();
		column.put("name", "order_no");
		column.put("type", "varchar");
		column.put("comment", "订单号");
		@SuppressWarnings("unchecked")
		List<Map<String, String>> columns = (List<Map<String, String>>) tableList.get(0).get("columns");
		columns.add(column);
		source.put("tables", tableList);
		sources.add(source);

		String catalog = DatasourceSchemaService.formatCatalog(sources, true);
		assertTrue(catalog.contains("[master]"));
		assertTrue(catalog.contains("orders:"));
		assertTrue(catalog.contains("order_no varchar 订单号"));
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
