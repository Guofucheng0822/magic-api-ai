package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.model.Option;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

	@Test
	void provenanceHelpersMatchCreateContract() {
		String description = AiProvenance.stampDescription(null);
		List<Option> options = AiProvenance.stampOptions(null);
		assertTrue(description.startsWith(AiProvenance.DESCRIPTION_MARKER));
		assertEquals("true", options.stream()
				.filter(o -> AiProvenance.OPTION_AI_GENERATED.equals(o.getName()))
				.findFirst()
				.map(o -> String.valueOf(o.getValue()))
				.orElse(null));
		assertEquals(AiProvenance.SOURCE_VALUE, options.stream()
				.filter(o -> AiProvenance.OPTION_AI_SOURCE.equals(o.getName()))
				.findFirst()
				.map(o -> String.valueOf(o.getValue()))
				.orElse(null));
	}
}
