package org.ssssssss.magicapi.core.resource;

import org.junit.jupiter.api.Test;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regression for upstream <a href="https://github.com/ssssssss-team/magic-api/issues/135">#135</a>:
 * cluster delete/move must clear {@code DatabaseResource.cachedContent} or peer nodes treat
 * deleted paths as still existing and refuse recreate.
 */
class DatabaseResourceCacheInvalidationTest {

	private static final String TABLE = "magic_api_file";
	private static final String DIR = "/magic-api/api/demo/";
	private static final String CHILD = DIR + "group.json";
	private static final String OTHER = "/magic-api/api/other/";

	@Test
	void staleCacheMakesExistsTrueWithoutHittingDb() {
		Map<String, String> cache = new ConcurrentHashMap<>();
		cache.put(DIR, "this is directory");
		JdbcTemplate template = failingTemplate();
		DatabaseResource resource = new DatabaseResource(template, TABLE, DIR, false, cache, null);

		assertTrue(resource.exists(), "cache hit must short-circuit exists()");
	}

	@Test
	void invalidateClearsPathPrefixSoExistsQueriesDbAndReturnsFalse() {
		Map<String, String> cache = new ConcurrentHashMap<>();
		cache.put(DIR, "this is directory");
		cache.put(CHILD, "{}");
		cache.put(OTHER, "this is directory");

		AtomicInteger dbHits = new AtomicInteger();
		JdbcTemplate template = new JdbcTemplate() {
			@Override
			@SuppressWarnings("unchecked")
			public <T> T queryForObject(String sql, Class<T> requiredType, Object... args) {
				dbHits.incrementAndGet();
				if (Long.class.equals(requiredType)) {
					return (T) Long.valueOf(0L);
				}
				throw new EmptyResultDataAccessException(1);
			}
		};

		DatabaseResource resource = new DatabaseResource(template, TABLE, DIR, false, cache, null);
		assertTrue(resource.exists());

		resource.invalidate();

		assertFalse(cache.containsKey(DIR));
		assertFalse(cache.containsKey(CHILD), "child keys under the path must be cleared");
		assertTrue(cache.containsKey(OTHER), "unrelated paths must remain");

		assertFalse(resource.exists(), "after invalidate, missing DB row means path is free to recreate");
		assertEquals(1, dbHits.get(), "exists() should consult DB once cache is empty");
	}

	@Test
	void invalidateOnMovedPathAllowsRecreateAtOldLocation() {
		Map<String, String> cache = new ConcurrentHashMap<>();
		String oldPath = "/magic-api/api/parent-a/folder/";
		String newPath = "/magic-api/api/parent-b/folder/";
		cache.put(oldPath, "this is directory");
		cache.put(newPath, "this is directory");

		JdbcTemplate template = new JdbcTemplate() {
			@Override
			@SuppressWarnings("unchecked")
			public <T> T queryForObject(String sql, Class<T> requiredType, Object... args) {
				if (Long.class.equals(requiredType)) {
					String path = String.valueOf(args[0]);
					return (T) Long.valueOf(newPath.equals(path) ? 1L : 0L);
				}
				throw new EmptyResultDataAccessException(1);
			}
		};

		DatabaseResource oldLocation = new DatabaseResource(template, TABLE, oldPath, false, cache, null);
		assertTrue(oldLocation.exists(), "pre-move cache still claims old path");

		oldLocation.invalidate();

		assertFalse(oldLocation.exists(), "old path free after move notify invalidates cache");
		assertTrue(cache.containsKey(newPath), "destination cache entry kept");
	}

	private static JdbcTemplate failingTemplate() {
		return new JdbcTemplate() {
			@Override
			public <T> T queryForObject(String sql, Class<T> requiredType, Object... args) {
				throw new AssertionError("DB must not be queried while cachedContent still holds the path");
			}
		};
	}
}
