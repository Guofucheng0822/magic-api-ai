package org.ssssssss.magicapi.mcp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.model.JsonBean;
import org.ssssssss.magicapi.core.model.MagicNotify;
import org.ssssssss.magicapi.core.model.SelectedResource;
import org.ssssssss.magicapi.core.service.MagicAPIService;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;
import org.ssssssss.magicapi.mcp.model.McpToolDescriptor;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicMcpProtocolHandlerTest {

	private MagicMcpProperties properties;
	private RecordingMagicAPIService apiService;
	private MagicMcpProtocolHandler handler;

	@BeforeEach
	void setUp() {
		properties = new MagicMcpProperties();
		properties.setServerName("magic-api-test");
		properties.setServerVersion("2.2.2");
		properties.setPathAllowlist(Collections.singletonList("/demo/**"));
		apiService = new RecordingMagicAPIService();
		MagicMcpToolRegistry registry = new MagicMcpToolRegistry(properties, null, null, "") {
			@Override
			public List<McpToolDescriptor> listTools() {
				Map<String, Object> schema = new LinkedHashMap<>();
				schema.put("type", "object");
				return Collections.singletonList(new McpToolDescriptor(
						"get_demo_echo", "Echo [GET /demo/echo]", schema,
						"GET", "/demo/echo", "api-1", "Echo"));
			}

			@Override
			public Optional<McpToolDescriptor> findByName(String toolName) {
				return listTools().stream().filter(t -> t.getName().equals(toolName)).findFirst();
			}
		};
		handler = new MagicMcpProtocolHandler(properties, registry, apiService, new ObjectMapper());
	}

	@Test
	void initializeReturnsCapabilities() {
		Map<String, Object> req = rpc(1, "initialize", Collections.emptyMap());
		Map<String, Object> resp = handler.handle(req);
		assertEquals("2.0", resp.get("jsonrpc"));
		assertEquals(1, resp.get("id"));
		@SuppressWarnings("unchecked")
		Map<String, Object> result = (Map<String, Object>) resp.get("result");
		assertEquals("2024-11-05", result.get("protocolVersion"));
		@SuppressWarnings("unchecked")
		Map<String, Object> serverInfo = (Map<String, Object>) result.get("serverInfo");
		assertEquals("magic-api-test", serverInfo.get("name"));
		assertNotNull(result.get("capabilities"));
	}

	@Test
	void toolsListReturnsDescriptors() {
		Map<String, Object> resp = handler.handle(rpc(2, "tools/list", null));
		@SuppressWarnings("unchecked")
		Map<String, Object> result = (Map<String, Object>) resp.get("result");
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> tools = (List<Map<String, Object>>) result.get("tools");
		assertEquals(1, tools.size());
		assertEquals("get_demo_echo", tools.get(0).get("name"));
	}

	@Test
	void toolsCallInvokesMagicApi() {
		apiService.nextResult = Collections.singletonMap("ok", true);
		Map<String, Object> args = new HashMap<>();
		args.put("q", "hi");
		Map<String, Object> params = new HashMap<>();
		params.put("name", "get_demo_echo");
		params.put("arguments", args);

		Map<String, Object> resp = handler.handle(rpc(3, "tools/call", params));
		@SuppressWarnings("unchecked")
		Map<String, Object> result = (Map<String, Object>) resp.get("result");
		assertFalse(Boolean.TRUE.equals(result.get("isError")));
		assertEquals("GET", apiService.lastMethod);
		assertEquals("/demo/echo", apiService.lastPath);
		assertEquals("hi", apiService.lastContext.get("q"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> content = (List<Map<String, Object>>) result.get("content");
		assertTrue(content.get(0).get("text").toString().contains("ok"));
	}

	@Test
	void toolsCallUnknownToolIsError() {
		Map<String, Object> params = new HashMap<>();
		params.put("name", "missing");
		params.put("arguments", Collections.emptyMap());
		Map<String, Object> resp = handler.handle(rpc(4, "tools/call", params));
		@SuppressWarnings("unchecked")
		Map<String, Object> result = (Map<String, Object>) resp.get("result");
		assertTrue(Boolean.TRUE.equals(result.get("isError")));
	}

	@Test
	void notificationReturnsAckMarker() {
		Map<String, Object> req = new LinkedHashMap<>();
		req.put("jsonrpc", "2.0");
		req.put("method", "notifications/initialized");
		Map<String, Object> resp = handler.handle(req);
		assertTrue(Boolean.TRUE.equals(resp.get("_notification")));
	}

	private static Map<String, Object> rpc(Object id, String method, Map<String, Object> params) {
		Map<String, Object> req = new LinkedHashMap<>();
		req.put("jsonrpc", "2.0");
		req.put("id", id);
		req.put("method", method);
		if (params != null) {
			req.put("params", params);
		}
		return req;
	}

	private static final class RecordingMagicAPIService implements MagicAPIService {
		String lastMethod;
		String lastPath;
		Map<String, Object> lastContext;
		Object nextResult = null;

		@Override
		@SuppressWarnings("unchecked")
		public <T> T execute(String method, String path, Map<String, Object> context) {
			this.lastMethod = method;
			this.lastPath = path;
			this.lastContext = context;
			return (T) nextResult;
		}

		@Override
		public <T> T call(String method, String path, Map<String, Object> context) {
			return execute(method, path, context);
		}

		@Override
		public <T> T invoke(String path, Map<String, Object> context) {
			return null;
		}

		@Override
		public boolean upload(InputStream inputStream, String mode) throws java.io.IOException {
			return false;
		}

		@Override
		public void download(String groupId, List<SelectedResource> resources, OutputStream os) throws java.io.IOException {
		}

		@Override
		public JsonBean<?> push(String target, String secretKey, String mode, List<SelectedResource> resources) {
			return null;
		}

		@Override
		public boolean processNotify(MagicNotify magicNotify) {
			return false;
		}
	}
}
