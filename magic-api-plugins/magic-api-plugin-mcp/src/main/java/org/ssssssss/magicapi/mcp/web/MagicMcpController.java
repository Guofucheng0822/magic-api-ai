package org.ssssssss.magicapi.mcp.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;
import org.ssssssss.magicapi.mcp.service.MagicMcpAuthSupport;
import org.ssssssss.magicapi.mcp.service.MagicMcpProtocolHandler;
import org.ssssssss.magicapi.mcp.service.MagicMcpSessionManager;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * MCP HTTP 端点：同步 JSON-RPC + SSE 传输。
 */
@RestController
@RequestMapping("${magic-api.mcp.base-path:/magic/mcp}")
public class MagicMcpController {

	private static final Logger logger = LoggerFactory.getLogger(MagicMcpController.class);

	private final MagicMcpProperties properties;
	private final MagicMcpProtocolHandler protocolHandler;
	private final MagicMcpSessionManager sessionManager;
	private final ObjectMapper objectMapper;

	public MagicMcpController(MagicMcpProperties properties,
							  MagicMcpProtocolHandler protocolHandler,
							  MagicMcpSessionManager sessionManager,
							  ObjectMapper objectMapper) {
		this.properties = properties;
		this.protocolHandler = protocolHandler;
		this.sessionManager = sessionManager;
		this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
	}

	/**
	 * 同步 JSON-RPC（便于测试与简单客户端；Streamable HTTP 完整实现见后续扩展）。
	 */
	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> rpc(@RequestBody Map<String, Object> body,
								 @RequestHeader(value = "Authorization", required = false) String authorization,
								 @RequestHeader(value = MagicMcpAuthSupport.HEADER_TOKEN, required = false) String tokenHeader) {
		ResponseEntity<?> denied = unauthorizedIfNeeded(authorization, tokenHeader);
		if (denied != null) {
			return denied;
		}
		Map<String, Object> response = protocolHandler.handle(body);
		if (Boolean.TRUE.equals(response.get("_notification"))) {
			return ResponseEntity.accepted().build();
		}
		return ResponseEntity.ok(response);
	}

	/**
	 * MCP SSE：连接后下发 endpoint 事件，后续响应经 message 事件回写。
	 */
	@GetMapping(value = "/sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public Object sse(@RequestHeader(value = "Authorization", required = false) String authorization,
					  @RequestHeader(value = MagicMcpAuthSupport.HEADER_TOKEN, required = false) String tokenHeader) {
		ResponseEntity<?> denied = unauthorizedIfNeeded(authorization, tokenHeader);
		if (denied != null) {
			return denied;
		}
		String sessionId = sessionManager.createSession(properties.getSseTimeoutMs());
		SseEmitter emitter = sessionManager.getEmitter(sessionId);
		String endpoint = normalizeBase(properties.getBasePath()) + "/message?sessionId=" + sessionId;
		try {
			emitter.send(SseEmitter.event().name("endpoint").data(endpoint));
		} catch (IOException e) {
			sessionManager.complete(sessionId);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(errorBody("Failed to open SSE: " + e.getMessage()));
		}
		return emitter;
	}

	/**
	 * MCP SSE 消息入口：JSON-RPC 经 SSE message 事件返回；无会话时回落为同步响应。
	 */
	@PostMapping(value = "/message", consumes = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<?> message(@RequestBody Map<String, Object> body,
									 @RequestParam(value = "sessionId", required = false) String sessionId,
									 @RequestHeader(value = "Authorization", required = false) String authorization,
									 @RequestHeader(value = MagicMcpAuthSupport.HEADER_TOKEN, required = false) String tokenHeader) {
		ResponseEntity<?> denied = unauthorizedIfNeeded(authorization, tokenHeader);
		if (denied != null) {
			return denied;
		}
		Map<String, Object> response = protocolHandler.handle(body);
		if (Boolean.TRUE.equals(response.get("_notification"))) {
			return ResponseEntity.accepted().build();
		}
		if (StringUtils.isNotBlank(sessionId) && sessionManager.getEmitter(sessionId) != null) {
			try {
				sessionManager.sendMessage(sessionId, objectMapper.writeValueAsString(response));
				return ResponseEntity.accepted().build();
			} catch (IOException e) {
				logger.warn("SSE message send failed for session {}: {}", sessionId, e.getMessage());
				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
						.body(errorBody("SSE send failed: " + e.getMessage()));
			}
		}
		return ResponseEntity.ok(response);
	}

	private ResponseEntity<?> unauthorizedIfNeeded(String authorization, String tokenHeader) {
		if (MagicMcpAuthSupport.isAuthorized(properties, authorization, tokenHeader)) {
			return null;
		}
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody("Unauthorized"));
	}

	private static Map<String, Object> errorBody(String message) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("error", message);
		return body;
	}

	private static String normalizeBase(String basePath) {
		String base = StringUtils.defaultIfBlank(basePath, "/magic/mcp").trim();
		if (!base.startsWith("/")) {
			base = "/" + base;
		}
		if (base.length() > 1 && base.endsWith("/")) {
			base = base.substring(0, base.length() - 1);
		}
		return base;
	}
}
