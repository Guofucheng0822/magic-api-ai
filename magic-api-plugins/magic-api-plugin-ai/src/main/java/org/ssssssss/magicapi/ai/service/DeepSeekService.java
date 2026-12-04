package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.function.Consumer;

/**
 * DeepSeek AI服务实现（兼容OpenAI接口格式）
 */
public class DeepSeekService implements AiService {

	private final OpenAiCompatibleClient client;

	public DeepSeekService(String apiUrl, String apiKey, String model) {
		this(apiUrl, apiKey, model, AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS, AiHttpSupport.DEFAULT_READ_TIMEOUT_MS);
	}

	public DeepSeekService(String apiUrl, String apiKey, String model, int connectTimeoutMs, int readTimeoutMs) {
		String url = apiUrl != null && !apiUrl.isEmpty() ? apiUrl : "https://api.deepseek.com/chat/completions";
		String effectiveModel = model != null && !model.isEmpty() ? model : "deepseek-chat";
		this.client = new OpenAiCompatibleClient(url, apiKey, effectiveModel, "DeepSeek",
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
