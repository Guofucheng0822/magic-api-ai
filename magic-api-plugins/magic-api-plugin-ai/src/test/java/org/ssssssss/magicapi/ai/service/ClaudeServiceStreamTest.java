package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClaudeServiceStreamTest {

	@Test
	void consumeClaudeSseTextEmitsTextDeltasUntilStop() throws Exception {
		String sse = ""
				+ "data: {\"type\":\"message_start\",\"message\":{}}\n"
				+ "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\"Hi\"}}\n"
				+ "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\"!\"}}\n"
				+ "data: {\"type\":\"message_stop\"}\n"
				+ "data: {\"type\":\"content_block_delta\",\"delta\":{\"type\":\"text_delta\",\"text\":\"nope\"}}\n";

		List<String> tokens = new ArrayList<>();
		ClaudeService.consumeClaudeSseText(sse, tokens::add);

		assertEquals(Arrays.asList("Hi", "!"), tokens);
	}

	@Test
	void consumeClaudeSseTextStopsOnError() throws Exception {
		String sse = ""
				+ "data: {\"type\":\"content_block_delta\",\"delta\":{\"text\":\"a\"}}\n"
				+ "data: {\"type\":\"error\",\"error\":{\"message\":\"rate limited\"}}\n"
				+ "data: {\"type\":\"content_block_delta\",\"delta\":{\"text\":\"b\"}}\n";

		List<String> tokens = new ArrayList<>();
		ClaudeService.consumeClaudeSseText(sse, tokens::add);

		assertEquals(2, tokens.size());
		assertEquals("a", tokens.get(0));
		assertTrue(tokens.get(1).contains("Claude错误: rate limited"));
	}
}
