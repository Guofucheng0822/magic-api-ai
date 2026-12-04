package org.ssssssss.magicapi.mcp.service;

import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP SSE 会话：sessionId → SseEmitter。
 */
public class MagicMcpSessionManager {

	private final Map<String, SseEmitter> sessions = new ConcurrentHashMap<>();

	public String createSession(long timeoutMs) {
		String sessionId = UUID.randomUUID().toString().replace("-", "");
		SseEmitter emitter = new SseEmitter(timeoutMs > 0 ? timeoutMs : 0L);
		emitter.onCompletion(() -> sessions.remove(sessionId, emitter));
		emitter.onTimeout(() -> sessions.remove(sessionId, emitter));
		emitter.onError(e -> sessions.remove(sessionId, emitter));
		sessions.put(sessionId, emitter);
		return sessionId;
	}

	public SseEmitter getEmitter(String sessionId) {
		return sessions.get(sessionId);
	}

	public boolean sendMessage(String sessionId, String json) throws IOException {
		SseEmitter emitter = sessions.get(sessionId);
		if (emitter == null) {
			return false;
		}
		emitter.send(SseEmitter.event().name("message").data(json));
		return true;
	}

	public void complete(String sessionId) {
		SseEmitter emitter = sessions.remove(sessionId);
		if (emitter != null) {
			emitter.complete();
		}
	}

	public int size() {
		return sessions.size();
	}
}
