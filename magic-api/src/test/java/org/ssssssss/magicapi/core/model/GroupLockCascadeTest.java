package org.ssssssss.magicapi.core.model;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.config.Constants;
import org.ssssssss.magicapi.utils.JsonUtils;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit coverage for group-level lock (upstream
 * <a href="https://github.com/ssssssss-team/magic-api/issues/124">#124</a>):
 * lock field persists on {@link Group}, and tree flatten is the cascade scope
 * used when locking a group and all descendants.
 */
class GroupLockCascadeTest {

	@Test
	void groupLockRoundTripsThroughJson() {
		Group group = new Group("g1", "crud");
		group.setType("api");
		group.setParentId(Constants.ROOT_ID);
		group.setLock(Constants.LOCK);

		String json = JsonUtils.toJsonString(group);
		Group restored = JsonUtils.readValue(json, Group.class);

		assertEquals(Constants.LOCK, restored.getLock());
		assertEquals("g1", restored.getId());
		assertEquals("crud", restored.getName());
	}

	@Test
	void copyPreservesLock() {
		Group group = new Group("g1", "crud");
		group.setLock(Constants.LOCK);
		assertEquals(Constants.LOCK, group.copy().getLock());

		group.setLock(Constants.UNLOCK);
		assertEquals(Constants.UNLOCK, group.copy().getLock());
	}

	@Test
	void unlockedGroupHasNullOrUnlockByDefault() {
		Group group = new Group("g1", "crud");
		assertNull(group.getLock());
	}

	@Test
	void treeFlatCollectsGroupAndNestedDescendantsForCascadeLock() {
		Group root = new Group("0", "root");
		Group parent = new Group("p", "parent");
		Group child = new Group("c", "child");
		Group grandchild = new Group("gc", "grandchild");
		Group sibling = new Group("s", "sibling");

		TreeNode<Group> rootNode = new TreeNode<>(root);
		TreeNode<Group> parentNode = new TreeNode<>(parent);
		TreeNode<Group> childNode = new TreeNode<>(child);
		TreeNode<Group> grandchildNode = new TreeNode<>(grandchild);
		TreeNode<Group> siblingNode = new TreeNode<>(sibling);

		rootNode.addChild(parentNode);
		rootNode.addChild(siblingNode);
		parentNode.addChild(childNode);
		childNode.addChild(grandchildNode);

		List<String> cascadeIds = parentNode.flat().stream()
				.map(Group::getId)
				.collect(Collectors.toList());

		assertEquals(List.of("p", "c", "gc"), cascadeIds);
		assertTrue(cascadeIds.contains("p"));
		assertTrue(!cascadeIds.contains("s"), "sibling must not be locked when locking parent");
	}
}
