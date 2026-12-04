package org.ssssssss.magicapi.mcp.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.model.ApiInfo;
import org.ssssssss.magicapi.core.model.DataType;
import org.ssssssss.magicapi.core.model.Parameter;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicMcpToolRegistryTest {

	@Test
	void sanitizeToolName() {
		assertEquals("get_demo_users", MagicMcpToolRegistry.sanitizeToolName("GET_/demo/users"));
		assertEquals("post_a_b", MagicMcpToolRegistry.sanitizeToolName("POST///a//b"));
		assertEquals("", MagicMcpToolRegistry.sanitizeToolName("!!!"));
		assertEquals("x", MagicMcpToolRegistry.sanitizeToolName("x"));
	}

	@Test
	void emptyAllowlistExposesNothing() {
		MagicMcpProperties props = new MagicMcpProperties();
		props.setPathAllowlist(Collections.emptyList());
		MagicMcpToolRegistry registry = new MagicMcpToolRegistry(props, null, null, "/api");
		assertTrue(registry.listTools().isEmpty());
	}

	@Test
	void pathAllowlistMatchesAntPatterns() {
		MagicMcpProperties props = new MagicMcpProperties();
		MagicMcpToolRegistry registry = new MagicMcpToolRegistry(props, null, null, "/api");
		List<String> patterns = Arrays.asList("/demo/**", "/health");
		assertTrue(registry.isPathAllowed("/demo/users", patterns));
		assertTrue(registry.isPathAllowed("/health", patterns));
		assertFalse(registry.isPathAllowed("/admin/secret", patterns));
	}

	@Test
	void uniqueToolNameAvoidsCollision() {
		MagicMcpProperties props = new MagicMcpProperties();
		MagicMcpToolRegistry registry = new MagicMcpToolRegistry(props, null, null, "");
		Set<String> used = new LinkedHashSet<>();
		String first = registry.uniqueToolName("GET", "/demo/users", "id-aaaa", used);
		String second = registry.uniqueToolName("GET", "/demo/users", "id-bbbb", used);
		assertEquals("get_demo_users", first);
		assertTrue(second.startsWith("get_demo_users_"));
		assertFalse(first.equals(second));
	}

	@Test
	void inputSchemaIncludesParameters() {
		MagicMcpProperties props = new MagicMcpProperties();
		MagicMcpToolRegistry registry = new MagicMcpToolRegistry(props, null, null, "");
		ApiInfo info = new ApiInfo();
		info.setName("List users");
		info.setMethod("GET");
		info.setPath("/users");
		Parameter page = new Parameter("page", "1");
		page.setDataType(DataType.Integer);
		page.setRequired(true);
		page.setDescription("页码");
		info.setParameters(Collections.singletonList(page));

		Map<String, Object> schema = registry.buildInputSchema(info);
		assertEquals("object", schema.get("type"));
		@SuppressWarnings("unchecked")
		Map<String, Object> properties = (Map<String, Object>) schema.get("properties");
		assertTrue(properties.containsKey("page"));
		assertTrue(properties.containsKey("headers"));
		@SuppressWarnings("unchecked")
		List<String> required = (List<String>) schema.get("required");
		assertTrue(required.contains("page"));
	}
}
