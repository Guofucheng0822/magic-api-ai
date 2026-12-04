package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;
import org.ssssssss.magicapi.ai.model.AiChatMessage;
import org.ssssssss.magicapi.ai.model.AiSession;
import org.ssssssss.magicapi.core.resource.FileResource;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiSessionStoreTest {

	@TempDir
	Path tempDir;

	private MagicAiProperties.SessionStoreConfig config;
	private AiSessionStore store;

	@BeforeEach
	void setUp() {
		config = new MagicAiProperties.SessionStoreConfig();
		config.setEnabled(true);
		config.setMaxSessions(3);
		config.setDirectory(".magic-ai-sessions");
		File root = tempDir.toFile();
		store = new AiSessionStore(config, new FileResource(root, false, root.getAbsolutePath()));
	}

	@Test
	void disabledRejectsMutations() {
		config.setEnabled(false);
		AiSession session = sample("a", "hello", 1L);
		IllegalStateException ex = assertThrows(IllegalStateException.class, () -> store.save("alice", session));
		assertTrue(ex.getMessage().contains("disabled"));
	}

	@Test
	void saveGetListDeleteRoundTrip() {
		AiSession saved = store.save("alice", sample(null, "按 dnum 查 ClickHouse", 10L));
		assertNotNull(saved.getId());
		assertEquals("按 dnum 查 ClickHouse", saved.getTitle());
		assertEquals(1, saved.getMessages().size());
		assertEquals("user", saved.getMessages().get(0).getRole());

		AiSession loaded = store.get("alice", saved.getId());
		assertNotNull(loaded);
		assertEquals(saved.getId(), loaded.getId());
		assertEquals("按 dnum 查 ClickHouse", loaded.getTitle());

		assertEquals(1, store.list("alice").size());
		assertTrue(store.delete("alice", saved.getId()));
		assertNull(store.get("alice", saved.getId()));
		assertTrue(store.list("alice").isEmpty());
	}

	@Test
	void ownersAreIsolated() {
		store.save("alice", sample("s1", "alice session", 1L));
		store.save("bob", sample("s1", "bob session", 2L));
		assertEquals("alice session", store.get("alice", "s1").getTitle());
		assertEquals("bob session", store.get("bob", "s1").getTitle());
		assertEquals(1, store.list("alice").size());
		assertEquals(1, store.list("bob").size());
	}

	@Test
	void replaceAllCapsAndOrdersByUpdatedAt() {
		List<AiSession> batch = new ArrayList<>();
		batch.add(sample("old", "old", 1L));
		batch.add(sample("mid", "mid", 2L));
		batch.add(sample("new", "new", 3L));
		batch.add(sample("extra", "extra", 4L));
		List<AiSession> kept = store.replaceAll("alice", batch);
		assertEquals(3, kept.size());
		assertEquals("extra", kept.get(0).getId());
		assertEquals("new", kept.get(1).getId());
		assertEquals("mid", kept.get(2).getId());
		assertNull(store.get("alice", "old"));
	}

	@Test
	void saveTrimsToMaxSessions() {
		store.save("alice", sample("a", "a", 1L));
		store.save("alice", sample("b", "b", 2L));
		store.save("alice", sample("c", "c", 3L));
		store.save("alice", sample("d", "d", 4L));
		List<AiSession> listed = store.list("alice");
		assertEquals(3, listed.size());
		assertEquals("d", listed.get(0).getId());
		assertFalse(listed.stream().anyMatch(s -> "a".equals(s.getId())));
	}

	@Test
	void sanitizeStripsPathTraversal() {
		assertEquals("_alice_bob", AiSessionStore.sanitizeToken("../alice/bob", "owner"));
		assertFalse(AiSessionStore.sanitizeToken("../alice/bob", "owner").contains("/"));
		assertFalse(AiSessionStore.sanitizeToken("../alice/bob", "owner").contains(".."));
		assertEquals("session", AiSessionStore.sanitizeToken("", "session"));
	}

	@Test
	void stripsUnknownRolesToUserAndKeepsOnlyChatFields() {
		AiSession incoming = new AiSession();
		incoming.setId("s1");
		incoming.setTitle("t");
		incoming.setUpdatedAt(5L);
		incoming.setMessages(Arrays.asList(
				new AiChatMessage("assistant", "ok"),
				new AiChatMessage("tool", "secret-should-become-user"),
				new AiChatMessage("system", "sys")
		));
		AiSession saved = store.save("alice", incoming);
		assertEquals("assistant", saved.getMessages().get(0).getRole());
		assertEquals("user", saved.getMessages().get(1).getRole());
		assertEquals("system", saved.getMessages().get(2).getRole());
	}

	@Test
	void statusDescribesEnabledFlag() {
		assertTrue((Boolean) store.describeStatus().get("sessionStoreEnabled"));
		config.setEnabled(false);
		assertFalse((Boolean) store.describeStatus().get("sessionStoreEnabled"));
	}

	private static AiSession sample(String id, String title, long updatedAt) {
		AiSession session = new AiSession();
		session.setId(id);
		session.setTitle(title);
		session.setUpdatedAt(updatedAt);
		session.setMessages(Arrays.asList(new AiChatMessage("user", title)));
		return session;
	}
}
