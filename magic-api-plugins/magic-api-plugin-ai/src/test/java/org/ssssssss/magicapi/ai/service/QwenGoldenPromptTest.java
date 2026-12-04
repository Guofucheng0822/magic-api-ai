package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Golden prompts for Qwen/DashScope query generation — hermetic fixtures, no live API.
 */
class QwenGoldenPromptTest {

	private static JsonNode suite;
	private static String schemaPrompt;

	@BeforeAll
	static void loadFixtures() throws Exception {
		suite = GoldenPromptSupport.loadCases();
		schemaPrompt = GoldenPromptSupport.schemaPrompt();
		assertEquals("qwen", suite.path("vendor").asText());
		assertEquals("dashscope", suite.path("provider").asText());
		assertTrue(suite.path("model").asText().startsWith("qwen"));
	}

	static Stream<Arguments> cases() throws Exception {
		if (suite == null) {
			loadFixtures();
		}
		List<Arguments> list = new ArrayList<>();
		for (JsonNode node : suite.path("cases")) {
			list.add(Arguments.of(node.path("id").asText(), node));
		}
		return list.stream();
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("cases")
	void skillMatchingAndPromptShape(String id, JsonNode testCase) throws Exception {
		String userMessage = testCase.path("userMessage").asText();
		List<String> skills = SkillPromptLoader.matchSkills(userMessage);

		for (JsonNode expected : testCase.path("expectedSkills")) {
			assertTrue(skills.contains(expected.asText()),
					() -> id + ": expected skill " + expected.asText() + " in " + skills);
		}
		assertTrue(skills.size() <= 3, id + ": matched more than 3 skills: " + skills);

		String systemPrompt = GoldenPromptSupport.buildQwenSystemPrompt(userMessage);
		for (JsonNode fragment : testCase.path("promptMustContain")) {
			assertTrue(systemPrompt.contains(fragment.asText()),
					() -> id + ": system prompt missing `" + fragment.asText() + "`");
		}
		for (JsonNode fragment : testCase.path("schemaMustContain")) {
			assertTrue(schemaPrompt.contains(fragment.asText()),
					() -> id + ": schema fixture missing `" + fragment.asText() + "`");
			assertTrue(systemPrompt.contains(fragment.asText()),
					() -> id + ": Qwen system prompt missing schema fragment `" + fragment.asText() + "`");
		}
	}

	@ParameterizedTest(name = "{0}")
	@MethodSource("cases")
	void mockedQwenReplyHasExpectedScriptShape(String id, JsonNode testCase) {
		String reply = testCase.path("mockAssistantReply").asText();
		String script = GoldenPromptSupport.extractScript(reply);
		assertNotNull(script, id + ": mock reply must contain a magicscript code fence");
		assertFalse(script.isEmpty(), id + ": extracted script empty");

		for (JsonNode fragment : testCase.path("expectedScriptFragments")) {
			assertTrue(script.contains(fragment.asText()),
					() -> id + ": script missing `" + fragment.asText() + "`\n" + script);
		}
		for (JsonNode fragment : testCase.path("forbiddenScriptFragments")) {
			assertFalse(script.contains(fragment.asText()),
					() -> id + ": script should not contain `" + fragment.asText() + "`\n" + script);
		}

		List<String> issues = GoldenPromptSupport.scriptIssues(script);
		assertTrue(issues.isEmpty(), id + ": scriptIssues=" + issues + "\n" + script);
		GoldenPromptSupport.assertReadOnlyShape(script);
	}

	@Test
	void mockDashScopeChatUsesGoldenSystemPromptAndReturnsScript() throws Exception {
		JsonNode first = suite.path("cases").get(0);
		String userMessage = first.path("userMessage").asText();
		String expectedReply = first.path("mockAssistantReply").asText();

		AiService mockQwen = new AiService() {
			@Override
			public AiChatResponse chat(AiChatRequest request) {
				String system = buildSystemPrompt(request) + "\n" + schemaPrompt;
				assertTrue(system.contains("orders"));
				assertTrue(system.contains("db.select"));
				assertEquals(userMessage, request.getMessage());
				AiChatResponse response = new AiChatResponse();
				response.setMessage(expectedReply);
				return response;
			}
		};

		AiChatRequest request = new AiChatRequest();
		request.setMessage(userMessage);
		request.setProvider("dashscope");
		request.setModel("qwen-plus");

		AiChatResponse response = mockQwen.chat(request);
		String script = GoldenPromptSupport.extractScript(response.getMessage());
		assertNotNull(script);
		assertTrue(script.contains("orders"));
		GoldenPromptSupport.assertReadOnlyShape(script);
	}

	@Test
	void openAiCompatibleMessagesCarryQwenSystemPrompt() throws Exception {
		JsonNode first = suite.path("cases").get(0);
		String userMessage = first.path("userMessage").asText();
		String systemPrompt = GoldenPromptSupport.buildQwenSystemPrompt(userMessage);

		AiChatRequest request = new AiChatRequest();
		request.setMessage(userMessage);
		request.setProvider("dashscope");
		request.setModel("qwen-plus");

		ArrayNode messages = OpenAiCompatibleClient.buildOpenAiMessages(
				new ObjectMapper(), request, systemPrompt);

		assertEquals("system", messages.get(0).path("role").asText());
		String systemContent = messages.get(0).path("content").asText();
		assertTrue(systemContent.contains("orders"));
		assertTrue(systemContent.contains("db.select"));
		assertTrue(SkillPromptLoader.matchSkills(userMessage).contains("skill-db-sql"));
		assertEquals("user", messages.get(messages.size() - 1).path("role").asText());
		assertEquals(userMessage, messages.get(messages.size() - 1).path("content").asText());
	}

	@Test
	void schemaFixtureListsBusinessTables() throws Exception {
		assertTrue(schemaPrompt.contains("[master]"));
		assertTrue(schemaPrompt.contains("orders:"));
		assertTrue(schemaPrompt.contains("order_item:"));
		assertTrue(schemaPrompt.contains("users:"));
		assertTrue(schemaPrompt.contains("customer_name"));
	}
}
