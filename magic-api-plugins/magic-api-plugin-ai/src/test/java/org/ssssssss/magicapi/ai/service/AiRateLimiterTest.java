package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiRateLimiterTest {

	@Test
	void rejectsWhenCapacityExhausted() {
		MagicAiProperties.RateLimitConfig config = new MagicAiProperties.RateLimitConfig();
		config.setEnabled(true);
		config.setCapacity(2);
		config.setRefillTokens(2);
		config.setRefillPeriodMs(60_000L);

		AiRateLimiter limiter = new AiRateLimiter(config);
		assertTrue(limiter.tryAcquire("user:a"));
		assertTrue(limiter.tryAcquire("user:a"));
		assertFalse(limiter.tryAcquire("user:a"));
	}

	@Test
	void isolatesKeys() {
		MagicAiProperties.RateLimitConfig config = new MagicAiProperties.RateLimitConfig();
		config.setEnabled(true);
		config.setCapacity(1);
		config.setRefillTokens(1);
		config.setRefillPeriodMs(60_000L);

		AiRateLimiter limiter = new AiRateLimiter(config);
		assertTrue(limiter.tryAcquire("ip:1.1.1.1"));
		assertFalse(limiter.tryAcquire("ip:1.1.1.1"));
		assertTrue(limiter.tryAcquire("ip:2.2.2.2"));
	}

	@Test
	void disabledAlwaysAllows() {
		MagicAiProperties.RateLimitConfig config = new MagicAiProperties.RateLimitConfig();
		config.setEnabled(false);
		config.setCapacity(1);

		AiRateLimiter limiter = new AiRateLimiter(config);
		assertTrue(limiter.tryAcquire("user:x"));
		assertTrue(limiter.tryAcquire("user:x"));
		assertTrue(limiter.tryAcquire("user:x"));
	}
}
