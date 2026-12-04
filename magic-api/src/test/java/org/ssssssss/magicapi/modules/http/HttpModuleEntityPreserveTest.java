package org.ssssssss.magicapi.modules.http;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Regression for ssssssss-team/magic-api#133 / #126:
 * execute() must not wipe a caller-supplied HttpEntity.
 */
class HttpModuleEntityPreserveTest {

	@Test
	void executePreservesCallerSuppliedHttpEntity() {
		CapturingRestTemplate template = new CapturingRestTemplate();
		HttpModule http = new HttpModule(template);

		Map<String, String> body = Collections.singletonMap("name", "123");
		HttpHeaders headers = new HttpHeaders();
		headers.set("X-Key", "hello");
		headers.setContentType(MediaType.APPLICATION_JSON);
		HttpEntity<Object> callerEntity = new HttpEntity<>(body, headers);

		http.connect("http://127.0.0.1/some-url")
				.entity(callerEntity)
				.post();

		assertNotNull(template.lastEntity);
		assertSame(callerEntity, template.lastEntity);
		assertEquals(body, template.lastEntity.getBody());
		assertEquals("hello", template.lastEntity.getHeaders().getFirst("X-Key"));
		assertEquals(MediaType.APPLICATION_JSON, template.lastEntity.getHeaders().getContentType());
		assertEquals(HttpMethod.POST, template.lastMethod);
	}

	@Test
	void executeBuildsEmptyEntityWhenNoneSupplied() {
		CapturingRestTemplate template = new CapturingRestTemplate();
		HttpModule http = new HttpModule(template);

		http.connect("http://127.0.0.1/some-url").get();

		assertNotNull(template.lastEntity);
		assertEquals(null, template.lastEntity.getBody());
		assertEquals(HttpMethod.GET, template.lastMethod);
	}

	@Test
	void executePrefersFormDataOverCallerEntity() {
		CapturingRestTemplate template = new CapturingRestTemplate();
		HttpModule http = new HttpModule(template);

		HttpEntity<Object> callerEntity = new HttpEntity<>(Collections.singletonMap("ignored", true));
		http.connect("http://127.0.0.1/some-url")
				.entity(callerEntity)
				.data("field", "value")
				.post();

		assertNotNull(template.lastEntity);
		@SuppressWarnings("unchecked")
		LinkedMultiValueMap<String, Object> form =
				(LinkedMultiValueMap<String, Object>) template.lastEntity.getBody();
		assertNotNull(form);
		assertEquals("value", form.getFirst("field"));
	}

	/**
	 * Captures the HttpEntity passed to exchange without performing a network call.
	 * HttpModule.execute uses the Map uriVariables overload.
	 */
	private static final class CapturingRestTemplate extends RestTemplate {
		HttpEntity<?> lastEntity;
		HttpMethod lastMethod;

		@Override
		public <T> ResponseEntity<T> exchange(String url, HttpMethod method, HttpEntity<?> requestEntity,
											  Class<T> responseType, Map<String, ?> uriVariables) {
			this.lastEntity = requestEntity;
			this.lastMethod = method;
			return new ResponseEntity<>(HttpStatus.OK);
		}
	}
}
