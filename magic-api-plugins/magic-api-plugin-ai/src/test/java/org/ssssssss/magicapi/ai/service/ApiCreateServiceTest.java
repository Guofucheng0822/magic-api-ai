package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;
import org.ssssssss.magicapi.core.model.Option;
import org.ssssssss.magicapi.core.service.MagicResourceService;

import java.lang.reflect.Proxy;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

	@Test
	void lockPublishedGroupSkippedWhenDisabled() {
		MagicAiProperties props = new MagicAiProperties();
		props.setLockAfterPublish(false);
		ApiCreateService service = new ApiCreateService(props);
		AtomicReference<String> locked = new AtomicReference<>();
		MagicResourceService resources = recordingLockService(locked);
		assertFalse(service.isLockAfterPublishEnabled());
		assertFalse(service.lockPublishedGroup(resources, "group-1"));
		assertEquals(null, locked.get());
	}

	@Test
	void lockPublishedGroupCallsResourceLockWhenEnabled() {
		MagicAiProperties props = new MagicAiProperties();
		props.setLockAfterPublish(true);
		ApiCreateService service = new ApiCreateService(props);
		AtomicReference<String> locked = new AtomicReference<>();
		MagicResourceService resources = recordingLockService(locked);
		assertTrue(service.isLockAfterPublishEnabled());
		assertTrue(service.lockPublishedGroup(resources, "group-ai"));
		assertEquals("group-ai", locked.get());
	}

	@Test
	void lockPublishedGroupToleratesBlankGroupId() {
		MagicAiProperties props = new MagicAiProperties();
		props.setLockAfterPublish(true);
		ApiCreateService service = new ApiCreateService(props);
		assertFalse(service.lockPublishedGroup(recordingLockService(new AtomicReference<>()), "  "));
		assertFalse(service.lockPublishedGroup(null, "group-ai"));
	}

	private static MagicResourceService recordingLockService(AtomicReference<String> locked) {
		return (MagicResourceService) Proxy.newProxyInstance(
				MagicResourceService.class.getClassLoader(),
				new Class<?>[]{MagicResourceService.class},
				(proxy, method, args) -> {
					if ("lock".equals(method.getName()) && args != null && args.length == 1 && args[0] instanceof String) {
						locked.set((String) args[0]);
						return true;
					}
					Class<?> type = method.getReturnType();
					if (type == boolean.class) {
						return false;
					}
					if (type == void.class) {
						return null;
					}
					return null;
				});
	}
}
