package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.function.Consumer;

/**
 * 智谱AI（GLM）服务实现
 */
public class ZhipuAiService implements AiService {

	private final OpenAiCompatibleClient client;

	public ZhipuAiService(String apiUrl, String apiKey, String model) {
		this(apiUrl, apiKey, model, AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS, AiHttpSupport.DEFAULT_READ_TIMEOUT_MS);
	}

	public ZhipuAiService(String apiUrl, String apiKey, String model, int connectTimeoutMs, int readTimeoutMs) {
		String url = apiUrl != null && !apiUrl.isEmpty()
				? apiUrl
				: "https://open.bigmodel.cn/api/paas/v4/chat/completions";
		String effectiveModel = model != null && !model.isEmpty() ? model : "glm-4";
		this.client = new OpenAiCompatibleClient(url, apiKey, effectiveModel, "智谱AI",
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
