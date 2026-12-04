package org.ssssssss.magicapi.core.web;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.exception.InvalidArgumentException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Covers batch id parsing for {@code /resource/lock} and {@code /resource/unlock}
 * without standing up Spring MVC.
 */
class ResourceLockIdResolverTest {

	@Test
	void singleIdStillWorksForEditorContextMenu() {
		assertEquals(List.of("file-1"), ResourceLockIds.resolve("file-1", null));
	}

	@Test
	void idsParamSupportsCommaSeparatedBatch() {
		assertEquals(List.of("a", "b", "c"), ResourceLockIds.resolve(null, "a,b,c"));
	}

	@Test
	void idAndIdsMergeWithoutDuplicate() {
		assertEquals(List.of("a", "b", "c"), ResourceLockIds.resolve("a", "a,b,c"));
	}

	@Test
	void blankEntriesAreIgnored() {
		assertEquals(List.of("a", "c"), ResourceLockIds.resolve(null, " a, ,c ,"));
	}

	@Test
	void missingIdsRejected() {
		assertThrows(InvalidArgumentException.class, () -> ResourceLockIds.resolve(null, "  , "));
		assertThrows(InvalidArgumentException.class, () -> ResourceLockIds.resolve(null, null));
		assertThrows(InvalidArgumentException.class, () -> ResourceLockIds.resolve("  ", null));
	}
}
