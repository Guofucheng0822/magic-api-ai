package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DashScopeServiceTest {

	@Test
	void resolveStreamUrlFromCompatibleCompletions() {
		assertEquals(
				"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl(
						"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions"));
	}

	@Test
	void resolveStreamUrlFromCompatibleBase() {
		assertEquals(
				"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl(
						"https://dashscope.aliyuncs.com/compatible-mode/v1/"));
	}

	@Test
	void resolveStreamUrlFromNativeGeneration() {
		assertEquals(
				"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl(
						"https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation"));
	}

	@Test
	void resolveStreamUrlPreservesCustomHost() {
		assertEquals(
				"https://dashscope-intl.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl(
						"https://dashscope-intl.aliyuncs.com/compatible-mode/v1"));
	}

	@Test
	void resolveStreamUrlFallsBackWhenEmpty() {
		assertEquals(
				"https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions",
				DashScopeService.resolveStreamUrl("  "));
	}
}
