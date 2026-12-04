package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.function.Consumer;

/**
 * MiniMax AI服务实现（OpenAI-compatible wire format + base_resp business errors）
 */
public class MiniMaxService implements AiService {

	private final OpenAiCompatibleClient client;

	public MiniMaxService(String apiUrl, String apiKey, String model) {
		this(apiUrl, apiKey, model, AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS, AiHttpSupport.DEFAULT_READ_TIMEOUT_MS);
	}

	public MiniMaxService(String apiUrl, String apiKey, String model, int connectTimeoutMs, int readTimeoutMs) {
		String url = apiUrl != null && !apiUrl.isEmpty()
				? apiUrl
				: "https://api.minimax.chat/v1/text/chatcompletion_v2";
		String effectiveModel = model != null && !model.isEmpty() ? model : "abab6.5s-chat";
		this.client = new OpenAiCompatibleClient(url, apiKey, effectiveModel, "MiniMax",
				connectTimeoutMs, readTimeoutMs, new MiniMaxHooks());
	}

	@Override
	public AiChatResponse chat(AiChatRequest request) {
		return client.chat(request, this::buildSystemPrompt);
	}

	@Override
	public void chatStream(AiChatRequest request, Consumer<String> onToken) {
		client.chatStream(request, this::buildSystemPrompt, onToken);
	}

	static final class MiniMaxHooks implements OpenAiCompatibleClient.ResponseHooks {

		@Override
		public AiChatResponse afterSyncResponse(JsonNode responseJson, String rawBody, Logger logger) {
			JsonNode baseResp = responseJson.path("base_resp");
			if (!baseResp.isMissingNode()) {
				int statusCode = baseResp.path("status_code").asInt(0);
				if (statusCode != 0) {
					String statusMsg = baseResp.path("status_msg").asText("未知错误");
					logger.error("MiniMax业务错误: code={}, msg={}", statusCode, statusMsg);
					return new AiChatResponse("MiniMax错误: " + statusMsg);
				}
			}
			String content = responseJson
					.path("choices")
					.path(0)
					.path("message")
					.path("content")
					.asText("");
			if (content.isEmpty()) {
				logger.warn("MiniMax返回内容为空，完整响应: {}", rawBody);
				return new AiChatResponse("MiniMax返回了空内容，请检查模型配置或稍后重试。");
			}
			return new AiChatResponse(content);
		}

		@Override
		public OpenAiCompatibleClient.StreamAction onStreamChunk(JsonNode chunk, Consumer<String> onToken,
																 Logger logger) {
			JsonNode baseResp = chunk.path("base_resp");
			if (!baseResp.isMissingNode() && baseResp.path("status_code").asInt(0) != 0) {
				String errMsg = baseResp.path("status_msg").asText("未知错误");
				logger.error("MiniMax流式业务错误: {}", errMsg);
				onToken.accept("\n\nMiniMax错误: " + errMsg);
				return OpenAiCompatibleClient.StreamAction.STOP;
			}
			return OpenAiCompatibleClient.StreamAction.DEFAULT;
		}
	}
}
