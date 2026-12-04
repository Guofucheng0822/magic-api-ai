package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiHttpSupportTest {

	@Test
	void createRestTemplateAppliesTimeouts() throws Exception {
		RestTemplate template = AiHttpSupport.createRestTemplate(2_500, 12_000);
		assertNotNull(template);
		ClientHttpRequestFactory factory = template.getRequestFactory();
		assertTrue(factory instanceof SimpleClientHttpRequestFactory);

		SimpleClientHttpRequestFactory simple = (SimpleClientHttpRequestFactory) factory;
		assertEquals(2_500, readInt(simple, "connectTimeout"));
		assertEquals(12_000, readInt(simple, "readTimeout"));
	}

	private static int readInt(Object target, String fieldName) throws Exception {
		Field field = SimpleClientHttpRequestFactory.class.getDeclaredField(fieldName);
		field.setAccessible(true);
		return field.getInt(target);
	}
}
