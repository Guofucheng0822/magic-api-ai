package org.ssssssss.magicapi.core.web;

import org.apache.commons.lang3.StringUtils;
import org.ssssssss.magicapi.core.config.JsonCodeConstants;
import org.ssssssss.magicapi.core.exception.InvalidArgumentException;

import java.util.ArrayList;
import java.util.List;

/**
 * Parses single {@code id} / batch {@code ids} for resource lock endpoints.
 */
final class ResourceLockIds {

	private ResourceLockIds() {
	}

	/**
	 * Accept either a single {@code id} (existing editor UI) or comma-separated {@code ids} for batch lock.
	 */
	static List<String> resolve(String id, String ids) {
		List<String> targetIds = new ArrayList<>();
		if (StringUtils.isNotBlank(ids)) {
			for (String part : ids.split(",")) {
				String trimmed = part.trim();
				if (!trimmed.isEmpty()) {
					targetIds.add(trimmed);
				}
			}
		}
		if (StringUtils.isNotBlank(id) && !targetIds.contains(id)) {
			targetIds.add(0, id);
		}
		if (targetIds.isEmpty()) {
			throw new InvalidArgumentException(JsonCodeConstants.FILE_NOT_FOUND);
		}
		return targetIds;
	}
}
