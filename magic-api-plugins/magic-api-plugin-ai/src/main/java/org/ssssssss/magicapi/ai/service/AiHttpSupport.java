package org.ssssssss.magicapi.ai.service;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.HttpURLConnection;

/**
 * Shared HTTP client helpers: RestTemplate and HttpURLConnection timeouts.
 */
public final class AiHttpSupport {

	public static final int DEFAULT_CONNECT_TIMEOUT_MS = 5_000;
	public static final int DEFAULT_READ_TIMEOUT_MS = 60_000;

	private AiHttpSupport() {
	}

	public static RestTemplate createRestTemplate(int connectTimeoutMs, int readTimeoutMs) {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Math.max(0, connectTimeoutMs));
		factory.setReadTimeout(Math.max(0, readTimeoutMs));
		return new RestTemplate(factory);
	}

	public static void applyTimeouts(HttpURLConnection conn, int connectTimeoutMs, int readTimeoutMs) {
		if (conn == null) {
			return;
		}
		conn.setConnectTimeout(Math.max(0, connectTimeoutMs));
		conn.setReadTimeout(Math.max(0, readTimeoutMs));
	}
}
