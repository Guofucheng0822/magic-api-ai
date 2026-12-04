package org.ssssssss.magicapi.ai.service;

/**
 * Thrown when AI provider/model configuration is missing or invalid.
 */
public class AiConfigurationException extends IllegalArgumentException {

	public AiConfigurationException(String message) {
		super(message);
	}
}
