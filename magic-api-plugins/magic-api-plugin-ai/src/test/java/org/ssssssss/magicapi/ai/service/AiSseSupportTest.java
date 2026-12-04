package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AiSseSupportTest {

	@Test
	void readDataLinesIgnoresNonDataAndStopsWhenPredicateFalse() throws Exception {
		String raw = ""
				+ ": comment\n"
				+ "event: ping\n"
				+ "data: one\n"
				+ "data: two\n"
				+ "data: three\n";
		List<String> seen = new ArrayList<>();
		AtomicInteger count = new AtomicInteger();
		try (BufferedReader reader = new BufferedReader(new StringReader(raw))) {
			AiSseSupport.readDataLines(reader, data -> {
				seen.add(data);
				return count.incrementAndGet() < 2;
			});
		}
		assertEquals(Arrays.asList("one", "two"), seen);
	}
}
