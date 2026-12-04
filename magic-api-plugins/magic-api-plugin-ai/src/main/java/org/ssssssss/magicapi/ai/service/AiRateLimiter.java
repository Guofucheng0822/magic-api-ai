package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.ai.config.MagicAiProperties;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple per-key token-bucket rate limiter for AI chat/query endpoints.
 */
public class AiRateLimiter {

	private final boolean enabled;
	private final int capacity;
	private final double refillPerMs;
	private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

	public AiRateLimiter(MagicAiProperties.RateLimitConfig config) {
		MagicAiProperties.RateLimitConfig effective = config != null ? config : new MagicAiProperties.RateLimitConfig();
		this.enabled = effective.isEnabled();
		this.capacity = Math.max(1, effective.getCapacity());
		long periodMs = Math.max(1L, effective.getRefillPeriodMs());
		int refillTokens = Math.max(1, effective.getRefillTokens());
		this.refillPerMs = (double) refillTokens / (double) periodMs;
	}

	/**
	 * @return true if the request is allowed
	 */
	public boolean tryAcquire(String key) {
		if (!enabled) {
			return true;
		}
		String bucketKey = (key == null || key.isEmpty()) ? "anonymous" : key;
		Bucket bucket = buckets.computeIfAbsent(bucketKey, k -> new Bucket(capacity));
		synchronized (bucket) {
			refill(bucket);
			if (bucket.tokens < 1.0d) {
				return false;
			}
			bucket.tokens -= 1.0d;
			return true;
		}
	}

	private void refill(Bucket bucket) {
		long now = System.currentTimeMillis();
		long elapsed = now - bucket.lastRefillMs;
		if (elapsed <= 0L) {
			return;
		}
		bucket.tokens = Math.min(capacity, bucket.tokens + elapsed * refillPerMs);
		bucket.lastRefillMs = now;
	}

	static final class Bucket {
		double tokens;
		long lastRefillMs;

		Bucket(int capacity) {
			this.tokens = capacity;
			this.lastRefillMs = System.currentTimeMillis();
		}
	}
}
