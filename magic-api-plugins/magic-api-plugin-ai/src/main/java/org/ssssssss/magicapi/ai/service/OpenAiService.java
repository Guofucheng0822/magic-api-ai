package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.function.Consumer;

/**
 * OpenAI兼容接口的AI服务实现（支持OpenAI、Azure OpenAI、本地大模型等）
 */
public class OpenAiService implements AiService {

	private final OpenAiCompatibleClient client;

	public OpenAiService(String apiUrl, String apiKey, String model) {
		this(apiUrl, apiKey, model, AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS, AiHttpSupport.DEFAULT_READ_TIMEOUT_MS);
	}

	public OpenAiService(String apiUrl, String apiKey, String model, int connectTimeoutMs, int readTimeoutMs) {
		String url = apiUrl != null && !apiUrl.isEmpty() ? apiUrl : "https://api.openai.com/v1/chat/completions";
		String effectiveModel = model != null && !model.isEmpty() ? model : "gpt-4o";
		this.client = new OpenAiCompatibleClient(url, apiKey, effectiveModel, "OpenAI",
				connectTimeoutMs, readTimeoutMs);
	}

	@Override
	public AiChatResponse chat(AiChatRequest request) {
		return client.chat(request, this::buildSystemPrompt);
	}

	@Override
	public void chatStream(AiChatRequest request, Consumer<String> onToken) {
		client.chatStream(request, this::buildSystemPrompt, onToken);
	}
}
