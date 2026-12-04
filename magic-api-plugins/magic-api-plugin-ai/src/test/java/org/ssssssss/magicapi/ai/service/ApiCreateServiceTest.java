package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ApiCreateServiceTest {

	@Test
	void buildsRequestPathFromGroupAndApi() {
		assertEquals("/ai/queryUser", ApiCreateService.buildRequestPath("/ai", "/queryUser"));
	}

	@Test
	void collapsesDuplicateSlashes() {
		assertEquals("/ai/queryUser", ApiCreateService.buildRequestPath("/ai/", "/queryUser"));
		assertEquals("/ai/queryUser", ApiCreateService.buildRequestPath("ai", "queryUser"));
	}

	@Test
	void toleratesNullSegments() {
		assertEquals("/ai", ApiCreateService.buildRequestPath("/ai", null));
		assertEquals("/queryUser", ApiCreateService.buildRequestPath(null, "/queryUser"));
	}
}
