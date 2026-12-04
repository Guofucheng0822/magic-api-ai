package org.ssssssss.magicapi.ai.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * Shared Server-Sent Events helpers for provider streaming.
 */
public final class AiSseSupport {

	private AiSseSupport() {
	}

	/**
	 * Read SSE lines and invoke {@code onData} for each {@code data:} payload
	 * (trimmed, without the {@code data: } prefix). Blank lines and non-data
	 * frames are ignored. Stops when {@code onData} returns {@code false}.
	 */
	public static void readDataLines(BufferedReader reader, ConsumerPredicate onData) throws IOException {
		String line;
		while ((line = reader.readLine()) != null) {
			if (!line.startsWith("data: ")) {
				continue;
			}
			String data = line.substring(6).trim();
			if (!onData.test(data)) {
				break;
			}
		}
	}

	@FunctionalInterface
	public interface ConsumerPredicate {
		/**
		 * @return {@code false} to stop reading
		 */
		boolean test(String data) throws IOException;
	}
}
