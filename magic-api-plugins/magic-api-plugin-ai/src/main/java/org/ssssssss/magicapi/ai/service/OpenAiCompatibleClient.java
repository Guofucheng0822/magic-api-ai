package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.ssssssss.magicapi.ai.model.AiChatMessage;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.StringReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Shared OpenAI-compatible chat/completions client (sync + SSE stream).
 * Used by OpenAI / DeepSeek / Zhipu / MiniMax / DashScope stream adapters.
 */
public final class OpenAiCompatibleClient {

	private static final Logger DEFAULT_LOGGER = LoggerFactory.getLogger(OpenAiCompatibleClient.class);

	private final String apiUrl;
	private final String apiKey;
	private final String model;
	private final String providerLabel;
	private final ObjectMapper objectMapper;
	private final RestTemplate restTemplate;
	private final int connectTimeoutMs;
	private final int readTimeoutMs;
	private final ResponseHooks hooks;
	private final Logger logger;

	public OpenAiCompatibleClient(String apiUrl, String apiKey, String model, String providerLabel,
								  int connectTimeoutMs, int readTimeoutMs) {
		this(apiUrl, apiKey, model, providerLabel, connectTimeoutMs, readTimeoutMs, ResponseHooks.NOOP, null);
	}

	public OpenAiCompatibleClient(String apiUrl, String apiKey, String model, String providerLabel,
								  int connectTimeoutMs, int readTimeoutMs, ResponseHooks hooks) {
		this(apiUrl, apiKey, model, providerLabel, connectTimeoutMs, readTimeoutMs, hooks, null);
	}

	OpenAiCompatibleClient(String apiUrl, String apiKey, String model, String providerLabel,
						   int connectTimeoutMs, int readTimeoutMs, ResponseHooks hooks, Logger logger) {
		this.apiUrl = Objects.requireNonNull(apiUrl, "apiUrl");
		this.apiKey = apiKey;
		this.model = Objects.requireNonNull(model, "model");
		this.providerLabel = providerLabel != null ? providerLabel : "AI";
		this.connectTimeoutMs = connectTimeoutMs;
		this.readTimeoutMs = readTimeoutMs;
		this.hooks = hooks != null ? hooks : ResponseHooks.NOOP;
		this.logger = logger != null ? logger : DEFAULT_LOGGER;
		this.objectMapper = new ObjectMapper();
		this.restTemplate = AiHttpSupport.createRestTemplate(connectTimeoutMs, readTimeoutMs);
	}

	public String getApiUrl() {
		return apiUrl;
	}

	public String getModel() {
		return model;
	}

	public AiChatResponse chat(AiChatRequest request, Function<AiChatRequest, String> systemPrompt) {
		return chatAt(apiUrl, request, systemPrompt);
	}

	public AiChatResponse chatAt(String url, AiChatRequest request, Function<AiChatRequest, String> systemPrompt) {
		try {
			ObjectNode requestBody = objectMapper.createObjectNode();
			requestBody.put("model", model);
			requestBody.put("stream", false);
			requestBody.set("messages", buildMessages(request, systemPrompt.apply(request)));

			String jsonBody = objectMapper.writeValueAsString(requestBody);

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.APPLICATION_JSON);
			headers.set("Authorization", "Bearer " + apiKey);

			HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
			ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

			if (response.getStatusCodeValue() != 200) {
				logger.error("{}接口请求失败，状态码: {}", providerLabel, response.getStatusCodeValue());
				return new AiChatResponse("AI服务请求失败，状态码: " + response.getStatusCodeValue());
			}

			String body = response.getBody();
			JsonNode responseJson = objectMapper.readTree(body);
			AiChatResponse hooked = hooks.afterSyncResponse(responseJson, body, logger);
			if (hooked != null) {
				return hooked;
			}

			String content = responseJson
					.path("choices")
					.path(0)
					.path("message")
					.path("content")
					.asText("");
			return new AiChatResponse(content);
		} catch (Exception e) {
			logger.error("{}服务调用异常", providerLabel, e);
			return new AiChatResponse("AI服务调用异常: " + e.getMessage());
		}
	}

	public void chatStream(AiChatRequest request, Function<AiChatRequest, String> systemPrompt,
						   Consumer<String> onToken) {
		chatStreamAt(apiUrl, request, systemPrompt, onToken);
	}

	public void chatStreamAt(String url, AiChatRequest request, Function<AiChatRequest, String> systemPrompt,
							 Consumer<String> onToken) {
		try {
			ObjectNode requestBody = objectMapper.createObjectNode();
			requestBody.put("model", model);
			requestBody.put("stream", true);
			requestBody.set("messages", buildMessages(request, systemPrompt.apply(request)));

			String jsonBody = objectMapper.writeValueAsString(requestBody);

			HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
			AiHttpSupport.applyTimeouts(conn, connectTimeoutMs, readTimeoutMs);
			conn.setRequestMethod("POST");
			conn.setDoOutput(true);
			conn.setRequestProperty("Content-Type", "application/json");
			conn.setRequestProperty("Authorization", "Bearer " + apiKey);
			conn.setRequestProperty("Accept", "text/event-stream");

			try (OutputStream os = conn.getOutputStream()) {
				os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
			}

			try (BufferedReader reader = new BufferedReader(
					new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
				consumeOpenAiSse(reader, objectMapper, hooks, onToken, logger);
			}
		} catch (Exception e) {
			logger.error("{}流式调用异常", providerLabel, e);
			onToken.accept("\n\nAI服务流式调用异常: " + e.getMessage());
		}
	}

	/**
	 * Build OpenAI-style messages array (system + optional code context + history + user).
	 */
	public ArrayNode buildMessages(AiChatRequest request, String systemPrompt) {
		return buildOpenAiMessages(objectMapper, request, systemPrompt);
	}

	static ArrayNode buildOpenAiMessages(ObjectMapper objectMapper, AiChatRequest request, String systemPrompt) {
		ArrayNode messages = objectMapper.createArrayNode();
		ObjectNode systemMsg = messages.addObject();
		systemMsg.put("role", "system");
		systemMsg.put("content", systemPrompt != null ? systemPrompt : "");
		if (request.getCurrentCode() != null && !request.getCurrentCode().trim().isEmpty()) {
			ObjectNode codeContextMsg = messages.addObject();
			codeContextMsg.put("role", "system");
			codeContextMsg.put("content", "当前编辑器中的代码：\n```magicscript\n" + request.getCurrentCode()
					+ "\n```\n请在回答时结合以上代码上下文。");
		}
		List<AiChatMessage> history = request.getHistory();
		if (history != null) {
			for (AiChatMessage msg : history) {
				ObjectNode historyMsg = messages.addObject();
				historyMsg.put("role", msg.getRole());
				historyMsg.put("content", msg.getContent());
			}
		}
		ObjectNode userMsg = messages.addObject();
		userMsg.put("role", "user");
		userMsg.put("content", request.getMessage());
		return messages;
	}

	/**
	 * Parse OpenAI-compatible SSE payloads. Package-visible for unit tests with mocked chunks.
	 */
	static void consumeOpenAiSse(BufferedReader reader, ObjectMapper objectMapper, ResponseHooks hooks,
								 Consumer<String> onToken, Logger logger) throws Exception {
		ResponseHooks effectiveHooks = hooks != null ? hooks : ResponseHooks.NOOP;
		Logger effectiveLogger = logger != null ? logger : DEFAULT_LOGGER;
		AiSseSupport.readDataLines(reader, data -> {
			if ("[DONE]".equals(data)) {
				return false;
			}
			JsonNode chunk = objectMapper.readTree(data);
			StreamAction action = effectiveHooks.onStreamChunk(chunk, onToken, effectiveLogger);
			if (action == StreamAction.STOP) {
				return false;
			}
			if (action == StreamAction.CONTINUE) {
				return true;
			}
			String content = chunk.path("choices").path(0)
					.path("delta").path("content").asText(null);
			if (content != null) {
				onToken.accept(content);
			}
			return true;
		});
	}

	/**
	 * Test helper: feed raw SSE text (including {@code data:} prefixes) through the OpenAI stream parser.
	 */
	public static void consumeOpenAiSseText(String sseText, ResponseHooks hooks, Consumer<String> onToken)
			throws Exception {
		try (BufferedReader reader = new BufferedReader(new StringReader(sseText))) {
			consumeOpenAiSse(reader, new ObjectMapper(), hooks, onToken, DEFAULT_LOGGER);
		}
	}

	public enum StreamAction {
		/** Apply default {@code delta.content} extraction. */
		DEFAULT,
		/** Hook handled the chunk; keep reading more SSE data. */
		CONTINUE,
		/** Hook handled the chunk; stop the stream. */
		STOP
	}

	/**
	 * Optional provider-specific hooks (e.g. MiniMax {@code base_resp}).
	 */
	public interface ResponseHooks {
		ResponseHooks NOOP = new ResponseHooks() {
		};

		/**
		 * Inspect sync JSON before default content extraction.
		 *
		 * @return non-null to short-circuit with this response; {@code null} to use default extraction
		 */
		default AiChatResponse afterSyncResponse(JsonNode responseJson, String rawBody, Logger logger) {
			return null;
		}

		/**
		 * Inspect a stream chunk before default {@code delta.content} handling.
		 */
		default StreamAction onStreamChunk(JsonNode chunk, Consumer<String> onToken, Logger logger) {
			return StreamAction.DEFAULT;
		}
	}
}
