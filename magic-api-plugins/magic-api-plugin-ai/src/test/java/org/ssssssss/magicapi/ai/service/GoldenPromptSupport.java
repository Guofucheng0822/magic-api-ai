package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Offline helpers for Qwen golden prompt fixtures (no live DashScope).
 */
final class GoldenPromptSupport {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private static final Pattern CODE_BLOCK = Pattern.compile("```[a-zA-Z0-9_-]*\\s*\\n?([\\s\\S]*?)```");

	private GoldenPromptSupport() {
	}

	static JsonNode loadCases() throws IOException {
		return readTree("golden/qwen/cases.json");
	}

	@SuppressWarnings("unchecked")
	static List<Map<String, Object>> loadSchema() throws IOException {
		try (InputStream in = resource("golden/qwen/schema.json")) {
			return MAPPER.readValue(in, List.class);
		}
	}

	static String schemaPrompt() throws IOException {
		return DatasourceSchemaService.formatCatalog(loadSchema(), true);
	}

	/**
	 * What Qwen would see offline: SkillPromptLoader system prompt + fixed schema fixture.
	 * Live DatasourceSchemaService is absent in unit tests, so schema is appended explicitly.
	 */
	static String buildQwenSystemPrompt(String userMessage) throws IOException {
		String base = SkillPromptLoader.buildPrompt(userMessage);
		String schema = schemaPrompt();
		if (base.contains(schema.trim())) {
			return base;
		}
		return base + "\n" + schema;
	}

	static String extractScript(String assistantReply) {
		if (assistantReply == null || assistantReply.isEmpty()) {
			return null;
		}
		Matcher matcher = CODE_BLOCK.matcher(assistantReply);
		return matcher.find() ? matcher.group(1).trim() : null;
	}

	/**
	 * Mirrors console scriptIssues checks used before rewrite.
	 */
	static List<String> scriptIssues(String code) {
		if (code == null) {
			return Collections.singletonList("脚本为空");
		}
		List<String> issues = new ArrayList<>();
		if (code.indexOf("\"\"\"") >= 0) {
			issues.add("不要使用三引号，SQL 用普通引号字符串");
		}
		if (Pattern.compile("&gt;|&lt;|&amp;gt;|&amp;lt;").matcher(code).find()) {
			issues.add("比较符直接写 >=、<=、>、<");
		}
		if (Pattern.compile("\\b(let|const)\\b").matcher(code).find()) {
			issues.add("不要使用 let 或 const，改成 var");
		}
		if (Pattern.compile("===|!==").matcher(code).find()) {
			issues.add("不要使用 === 或 !==");
		}
		if (code.contains("=>")) {
			issues.add("不要使用箭头函数");
		}
		if (Pattern.compile("for\\s*\\(\\s*var\\s+\\w+\\s*=").matcher(code).find()) {
			issues.add("不要写 for (var i = 0; ...)，改成 for (item in list)");
		}
		if (Pattern.compile("\\.map\\s*\\(").matcher(code).find() || Pattern.compile("\\.length\\b").matcher(code).find()) {
			issues.add("不要使用 .map() 或 .length");
		}
		return issues;
	}

	static void assertReadOnlyShape(String script) {
		ScriptQueryService.checkReadOnly(script);
	}

	private static JsonNode readTree(String path) throws IOException {
		try (InputStream in = resource(path)) {
			return MAPPER.readTree(in);
		}
	}

	private static InputStream resource(String path) {
		InputStream in = GoldenPromptSupport.class.getClassLoader().getResourceAsStream(path);
		if (in == null) {
			throw new IllegalStateException("Missing test resource: " + path);
		}
		return in;
	}
}
