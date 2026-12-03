package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkillPromptLoaderTest {

	@Test
	void defaultsWhenMessageEmpty() {
		List<String> skills = SkillPromptLoader.matchSkills("  ");
		assertEquals(2, skills.size());
		assertTrue(skills.contains("skill-db-sql"));
		assertTrue(skills.contains("skill-request-response"));
	}

	@Test
	void matchesSqlKeywords() {
		List<String> skills = SkillPromptLoader.matchSkills("帮我写一个分页 select 查询列表");
		assertTrue(skills.contains("skill-db-sql"));
		assertTrue(skills.size() <= 3);
	}

	@Test
	void matchesHttpClientKeywords() {
		List<String> skills = SkillPromptLoader.matchSkills("调用第三方 HTTP 远程接口");
		assertTrue(skills.contains("skill-http-client"));
	}
}
