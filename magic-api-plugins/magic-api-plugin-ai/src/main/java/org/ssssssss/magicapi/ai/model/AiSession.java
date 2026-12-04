package org.ssssssss.magicapi.ai.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Persisted AI chat session (role/content only — same surface as console localStorage).
 */
public class AiSession {

	private String id;

	private String title;

	private long updatedAt;

	private List<AiChatMessage> messages = new ArrayList<>();

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public long getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(long updatedAt) {
		this.updatedAt = updatedAt;
	}

	public List<AiChatMessage> getMessages() {
		return messages;
	}

	public void setMessages(List<AiChatMessage> messages) {
		this.messages = messages == null ? new ArrayList<>() : messages;
	}
}
