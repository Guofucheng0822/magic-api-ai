package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.model.AiChatMessage;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiCompatibleClientTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void buildMessagesIncludesSystemHistoryAndUser() {
		AiChatRequest request = new AiChatRequest();
		request.setMessage("写一个查询");
		request.setCurrentCode("return db.select('select 1');");
		request.setHistory(Arrays.asList(
				msg("user", "你好"),
				msg("assistant", "你好！有什么可以帮你？")
		));

		ArrayNode messages = OpenAiCompatibleClient.buildOpenAiMessages(
				objectMapper, request, "SYSTEM_PROMPT");

		assertEquals(5, messages.size());
		assertEquals("system", messages.get(0).path("role").asText());
		assertEquals("SYSTEM_PROMPT", messages.get(0).path("content").asText());
		assertEquals("system", messages.get(1).path("role").asText());
		assertTrue(messages.get(1).path("content").asText().contains("select 1"));
		assertEquals("user", messages.get(2).path("role").asText());
		assertEquals("你好", messages.get(2).path("content").asText());
		assertEquals("assistant", messages.get(3).path("role").asText());
		assertEquals("user", messages.get(4).path("role").asText());
		assertEquals("写一个查询", messages.get(4).path("content").asText());
	}

	@Test
	void consumeOpenAiSseTextEmitsDeltaChunksUntilDone() throws Exception {
		String sse = ""
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"Hel\"}}]}\n"
				+ "\n"
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"lo\"}}]}\n"
				+ "data: [DONE]\n"
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"ignored\"}}]}\n";

		List<String> tokens = new ArrayList<>();
		OpenAiCompatibleClient.consumeOpenAiSseText(sse, OpenAiCompatibleClient.ResponseHooks.NOOP, tokens::add);

		assertEquals(Arrays.asList("Hel", "lo"), tokens);
	}

	@Test
	void consumeOpenAiSseTextSkipsNullDeltaContent() throws Exception {
		String sse = ""
				+ "data: {\"choices\":[{\"delta\":{}}]}\n"
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"ok\"}}]}\n"
				+ "data: [DONE]\n";

		List<String> tokens = new ArrayList<>();
		OpenAiCompatibleClient.consumeOpenAiSseText(sse, null, tokens::add);

		assertEquals(Arrays.asList("ok"), tokens);
	}

	@Test
	void miniMaxHooksStopStreamOnBusinessError() throws Exception {
		String sse = ""
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"partial\"}}]}\n"
				+ "data: {\"base_resp\":{\"status_code\":1001,\"status_msg\":\"quota exceeded\"},"
				+ "\"choices\":[{\"delta\":{\"content\":\"more\"}}]}\n"
				+ "data: {\"choices\":[{\"delta\":{\"content\":\"after\"}}]}\n";

		List<String> tokens = new ArrayList<>();
		OpenAiCompatibleClient.consumeOpenAiSseText(sse, new MiniMaxService.MiniMaxHooks(), tokens::add);

		assertEquals(2, tokens.size());
		assertEquals("partial", tokens.get(0));
		assertTrue(tokens.get(1).contains("MiniMax错误: quota exceeded"));
	}

	@Test
	void miniMaxHooksRejectEmptySyncContent() {
		MiniMaxService.MiniMaxHooks hooks = new MiniMaxService.MiniMaxHooks();
		JsonNode empty = objectMapper.createObjectNode()
				.set("choices", objectMapper.createArrayNode()
						.add(objectMapper.createObjectNode()
								.set("message", objectMapper.createObjectNode().put("content", ""))));
		AiChatResponse response = hooks.afterSyncResponse(empty, "{}", org.slf4j.LoggerFactory.getLogger("test"));
		assertTrue(response.getMessage().contains("空内容"));
	}

	@Test
	void dashScopeDefaultsRemainQwen() {
		DashScopeService service = new DashScopeService(null, "key", null, 1000, 2000);
		assertEquals(
				"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl(null));
		// ensure service constructs without NPE using Qwen defaults
		assertTrue(service instanceof AiService);
	}

	private static AiChatMessage msg(String role, String content) {
		AiChatMessage message = new AiChatMessage();
		message.setRole(role);
		message.setContent(content);
		return message;
	}
}
