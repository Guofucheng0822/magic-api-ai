package org.ssssssss.magicapi.ai.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.ssssssss.magicapi.ai.config.MagicAiProperties;
import org.ssssssss.magicapi.ai.model.AiChatMessage;
import org.ssssssss.magicapi.ai.model.AiSession;
import org.ssssssss.magicapi.core.resource.Resource;
import org.ssssssss.magicapi.utils.JsonUtils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Optional AI chat session persistence under Magic API workspace resource storage
 * ({@code {workspace}/{directory}/{owner}/{id}.json}).
 */
public class AiSessionStore {

	private static final Logger logger = LoggerFactory.getLogger(AiSessionStore.class);

	private static final String DISABLED = "AI session store is disabled (magic-api.ai.session-store.enabled=false)";

	private final MagicAiProperties.SessionStoreConfig config;

	private final Resource workspace;

	public AiSessionStore(MagicAiProperties.SessionStoreConfig config, Resource workspace) {
		this.config = config == null ? new MagicAiProperties.SessionStoreConfig() : config;
		this.workspace = workspace;
	}

	public boolean isEnabled() {
		return config.isEnabled();
	}

	public MagicAiProperties.SessionStoreConfig getConfig() {
		return config;
	}

	public List<AiSession> list(String owner) {
		ensureEnabled();
		List<AiSession> sessions = readAll(owner);
		sessions.sort(Comparator.comparingLong(AiSession::getUpdatedAt).reversed());
		return sessions;
	}

	public AiSession get(String owner, String id) {
		ensureEnabled();
		String safeId = sanitizeToken(id, "session");
		Resource file = sessionFile(owner, safeId);
		if (file == null || !file.exists() || file.isDirectory()) {
			return null;
		}
		return readSession(file);
	}

	public AiSession save(String owner, AiSession incoming) {
		ensureEnabled();
		AiSession session = normalize(incoming);
		writeSession(owner, session);
		trimToMax(owner, session.getId());
		return session;
	}

	public boolean delete(String owner, String id) {
		ensureEnabled();
		String safeId = sanitizeToken(id, "session");
		Resource file = sessionFile(owner, safeId);
		if (file == null || !file.exists()) {
			return false;
		}
		return file.delete();
	}

	/**
	 * Replace the owner's session set (console localStorage sync). Newest first; capped by maxSessions.
	 */
	public List<AiSession> replaceAll(String owner, List<AiSession> incoming) {
		ensureEnabled();
		List<AiSession> next = new ArrayList<>();
		if (incoming != null) {
			for (AiSession item : incoming) {
				if (item == null) {
					continue;
				}
				next.add(normalize(item));
			}
		}
		next.sort(Comparator.comparingLong(AiSession::getUpdatedAt).reversed());
		int max = Math.max(1, config.getMaxSessions());
		if (next.size() > max) {
			next = new ArrayList<>(next.subList(0, max));
		}

		Resource ownerDir = ownerDirectory(owner, true);
		for (Resource existing : ownerDir.files(".json")) {
			existing.delete();
		}
		for (AiSession session : next) {
			writeSession(owner, session);
		}
		return next;
	}

	public Map<String, Object> describeStatus() {
		Map<String, Object> status = new LinkedHashMap<>();
		status.put("sessionStoreEnabled", config.isEnabled());
		status.put("sessionStoreMaxSessions", config.getMaxSessions());
		return status;
	}

	private void ensureEnabled() {
		if (!config.isEnabled()) {
			throw new IllegalStateException(DISABLED);
		}
		if (workspace == null) {
			throw new IllegalStateException("Magic API workspace is not available");
		}
	}

	private List<AiSession> readAll(String owner) {
		Resource ownerDir = ownerDirectory(owner, false);
		if (ownerDir == null || !ownerDir.exists()) {
			return new ArrayList<>();
		}
		List<AiSession> sessions = new ArrayList<>();
		for (Resource file : ownerDir.files(".json")) {
			AiSession session = readSession(file);
			if (session != null) {
				sessions.add(session);
			}
		}
		return sessions;
	}

	private void trimToMax(String owner, String keepId) {
		List<AiSession> sessions = readAll(owner);
		sessions.sort(Comparator.comparingLong(AiSession::getUpdatedAt).reversed());
		int max = Math.max(1, config.getMaxSessions());
		if (sessions.size() <= max) {
			return;
		}
		for (int i = max; i < sessions.size(); i++) {
			AiSession extra = sessions.get(i);
			if (extra.getId() != null && extra.getId().equals(keepId)) {
				continue;
			}
			delete(owner, extra.getId());
		}
		// If still over max because keepId was outside the window, drop oldest excluding keepId.
		sessions = readAll(owner);
		sessions.sort(Comparator.comparingLong(AiSession::getUpdatedAt).reversed());
		while (sessions.size() > max) {
			AiSession drop = null;
			for (int i = sessions.size() - 1; i >= 0; i--) {
				if (!keepId.equals(sessions.get(i).getId())) {
					drop = sessions.get(i);
					break;
				}
			}
			if (drop == null) {
				break;
			}
			delete(owner, drop.getId());
			sessions = readAll(owner);
			sessions.sort(Comparator.comparingLong(AiSession::getUpdatedAt).reversed());
		}
	}

	private AiSession normalize(AiSession incoming) {
		AiSession session = new AiSession();
		String id = incoming.getId() == null || incoming.getId().trim().isEmpty()
				? UUID.randomUUID().toString().replace("-", "")
				: sanitizeToken(incoming.getId(), "session");
		session.setId(id);
		String title = incoming.getTitle() == null ? "" : incoming.getTitle().trim();
		if (title.length() > 80) {
			title = title.substring(0, 80);
		}
		session.setTitle(title);
		session.setUpdatedAt(incoming.getUpdatedAt() > 0 ? incoming.getUpdatedAt() : System.currentTimeMillis());
		List<AiChatMessage> messages = new ArrayList<>();
		if (incoming.getMessages() != null) {
			for (AiChatMessage message : incoming.getMessages()) {
				if (message == null) {
					continue;
				}
				String role = message.getRole() == null ? "" : message.getRole().trim().toLowerCase(Locale.ROOT);
				String content = message.getContent() == null ? "" : message.getContent();
				if (role.isEmpty() && content.isEmpty()) {
					continue;
				}
				if (!"user".equals(role) && !"assistant".equals(role) && !"system".equals(role)) {
					role = "user";
				}
				messages.add(new AiChatMessage(role, content));
			}
		}
		session.setMessages(messages);
		return session;
	}

	private void writeSession(String owner, AiSession session) {
		Resource file = sessionFile(owner, session.getId());
		String json = JsonUtils.toJsonStringWithoutPretty(session);
		if (json == null || !file.write(json)) {
			throw new IllegalStateException("Failed to write AI session " + session.getId());
		}
	}

	private AiSession readSession(Resource file) {
		try {
			byte[] bytes = file.read();
			if (bytes == null || bytes.length == 0) {
				return null;
			}
			AiSession session = JsonUtils.readValue(new String(bytes, StandardCharsets.UTF_8), AiSession.class);
			if (session == null) {
				return null;
			}
			return normalize(session);
		} catch (Exception e) {
			logger.warn("Skip corrupt AI session file {}: {}", file.name(), e.getMessage());
			return null;
		}
	}

	private Resource sessionFile(String owner, String id) {
		Resource ownerDir = ownerDirectory(owner, true);
		return ownerDir.getResource(id + ".json");
	}

	private Resource ownerDirectory(String owner, boolean create) {
		Resource root = rootDirectory(create);
		if (root == null) {
			return null;
		}
		String safeOwner = sanitizeToken(owner == null || owner.trim().isEmpty() ? "anonymous" : owner, "owner");
		Resource ownerDir = root.getDirectory(safeOwner);
		if (create && !ownerDir.exists()) {
			ownerDir.mkdir();
		}
		return ownerDir;
	}

	private Resource rootDirectory(boolean create) {
		String dir = config.getDirectory() == null || config.getDirectory().trim().isEmpty()
				? ".magic-ai-sessions"
				: config.getDirectory().trim();
		// Prevent path traversal in configured directory name.
		dir = dir.replace("\\", "/");
		while (dir.startsWith("./")) {
			dir = dir.substring(2);
		}
		if (dir.contains("..") || dir.startsWith("/") || dir.contains("/")) {
			dir = ".magic-ai-sessions";
		}
		Resource root = workspace.getDirectory(dir);
		if (create && !root.exists()) {
			root.mkdir();
		}
		return root;
	}

	static String sanitizeToken(String raw, String fallback) {
		String value = raw == null ? "" : raw.trim();
		if (value.isEmpty()) {
			value = fallback;
		}
		// Drop path separators / traversal first, then keep a conservative token charset.
		String cleaned = value
				.replace("\\", "/")
				.replace("..", "_")
				.replace("/", "_")
				.replaceAll("[^A-Za-z0-9._-]", "_")
				.replaceAll("_+", "_");
		while (cleaned.startsWith(".")) {
			cleaned = cleaned.substring(1);
		}
		if (cleaned.isEmpty() || cleaned.equals(".") || cleaned.equals("_")) {
			cleaned = fallback;
		}
		if (cleaned.length() > 64) {
			cleaned = cleaned.substring(0, 64);
		}
		return cleaned;
	}

	/** Test helper: list stored file names for an owner. */
	List<String> listFileNames(String owner) {
		Resource ownerDir = ownerDirectory(owner, false);
		if (ownerDir == null || !ownerDir.exists()) {
			return new ArrayList<>();
		}
		return ownerDir.files(".json").stream().map(Resource::name).collect(Collectors.toList());
	}
}
