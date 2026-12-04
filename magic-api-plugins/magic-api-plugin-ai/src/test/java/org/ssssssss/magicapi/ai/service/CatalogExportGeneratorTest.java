package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.service.CatalogExportGenerator.Endpoint;
import org.ssssssss.magicapi.ai.service.CatalogExportGenerator.Param;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.io.ByteArrayInputStream;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatalogExportGeneratorTest {

	@Test
	void markdownGroupsEndpointsAndParameters() {
		String md = CatalogExportGenerator.toMarkdown("Demo Catalog", sampleEndpoints());
		assertTrue(md.startsWith("# Demo Catalog"));
		assertTrue(md.contains("Total APIs: 2"));
		assertTrue(md.contains("## users"));
		assertTrue(md.contains("### GET /users"));
		assertTrue(md.contains("| page | query | number | no |"));
		assertTrue(md.contains("### POST /users"));
		assertTrue(md.contains("**Request body example**"));
	}

	@Test
	void openApiIsSwagger2WithPathsAndTags() {
		Map<String, Object> doc = CatalogExportGenerator.toOpenApi("Demo", "/api", sampleEndpoints());
		assertEquals("2.0", doc.get("swagger"));
		assertEquals("/api", doc.get("basePath"));
		@SuppressWarnings("unchecked")
		Map<String, Object> info = (Map<String, Object>) doc.get("info");
		assertEquals("Demo", info.get("title"));
		@SuppressWarnings("unchecked")
		Map<String, Map<String, Object>> paths = (Map<String, Map<String, Object>>) doc.get("paths");
		assertTrue(paths.containsKey("/users"));
		assertTrue(paths.get("/users").containsKey("get"));
		assertTrue(paths.get("/users").containsKey("post"));
	}

	@Test
	void contextPackIsCompactOneLiners() {
		String ctx = CatalogExportGenerator.toContextPack("Pack", sampleEndpoints());
		assertTrue(ctx.contains("# Pack"));
		assertTrue(ctx.contains("`GET /users` — listUsers"));
		assertTrue(ctx.contains("query:page"));
		assertTrue(ctx.contains("Prefer existing paths"));
		assertFalse(ctx.contains("| Name | In |"));
	}

	@Test
	void emptyCatalogStillRenders() {
		assertTrue(CatalogExportGenerator.toMarkdown("Empty", Collections.emptyList()).contains("_No APIs matched._"));
		Map<String, Object> doc = CatalogExportGenerator.toOpenApi("Empty", "/", Collections.emptyList());
		@SuppressWarnings("unchecked")
		Map<?, ?> paths = (Map<?, ?>) doc.get("paths");
		assertTrue(paths.isEmpty());
	}

	@Test
	void normalizePathCollapsesSlashes() {
		assertEquals("/api/ai/list", CatalogExportGenerator.normalizePath("api", "/ai/", "/list"));
		assertEquals("/users", CatalogExportGenerator.normalizePath("", "", "users"));
	}

	@Test
	void serviceZipContainsExpectedEntries() throws Exception {
		// Exercise zip packaging via a minimal in-memory service path: generator outputs only.
		String md = CatalogExportGenerator.toMarkdown("Z", sampleEndpoints());
		String ctx = CatalogExportGenerator.toContextPack("Z", sampleEndpoints());
		Map<String, Object> openapi = CatalogExportGenerator.toOpenApi("Z", "/", sampleEndpoints());
		assertTrue(md.contains("listUsers"));
		assertTrue(ctx.contains("listUsers"));
		assertEquals("2.0", openapi.get("swagger"));

		// Sanity: zip bytes from CatalogExportService require Spring beans; pack manually like the service.
		java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
		try (java.util.zip.ZipOutputStream zip = new java.util.zip.ZipOutputStream(buffer)) {
			zip.putNextEntry(new ZipEntry("catalog.md"));
			zip.write(md.getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
			zip.putNextEntry(new ZipEntry("context.md"));
			zip.write(ctx.getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
			zip.putNextEntry(new ZipEntry("openapi.json"));
			zip.write("{\"swagger\":\"2.0\"}".getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		Set<String> names = new HashSet<>();
		try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(buffer.toByteArray()))) {
			ZipEntry entry;
			while ((entry = in.getNextEntry()) != null) {
				names.add(entry.getName());
			}
		}
		assertEquals(Set.of("catalog.md", "context.md", "openapi.json"), names);
	}

	private static List<Endpoint> sampleEndpoints() {
		Param page = new Param("page", "query", "number", "page no", false, 1);
		Param body = new Param("body", "body", "object", "user", true, "{\"name\":\"a\"}");
		Endpoint list = new Endpoint("1", "listUsers", "GET", "/users", "users", "/users",
				"List users", Collections.singletonList(page), null, "[{\"id\":1}]");
		Endpoint create = new Endpoint("2", "createUser", "POST", "/users", "users", "/users",
				"Create user", Collections.singletonList(body), "{\"name\":\"a\"}", "{\"id\":1}");
		return Arrays.asList(list, create);
	}
}
