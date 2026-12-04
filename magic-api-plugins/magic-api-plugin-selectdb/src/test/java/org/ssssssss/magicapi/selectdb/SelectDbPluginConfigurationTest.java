package org.ssssssss.magicapi.selectdb;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelectDbPluginConfigurationTest {

	@Test
	void defaultsUseSslTrueWhenMissing() {
		String url = SelectDbPluginConfiguration.jdbcUrl("127.0.0.1:9030", "demo");
		assertTrue(url.toLowerCase().contains("usessl=true"));
		assertFalse(url.toLowerCase().contains("usessl=false"));
	}

	@Test
	void respectsExplicitUseSslFalse() {
		String url = SelectDbPluginConfiguration.jdbcUrl("127.0.0.1:9030", "demo", false);
		assertTrue(url.toLowerCase().contains("usessl=false"));
	}

	@Test
	void preservesUseSslAlreadyInAddress() {
		String url = SelectDbPluginConfiguration.jdbcUrl("jdbc:mysql://127.0.0.1:9030/demo?useSSL=false", "", true);
		assertTrue(url.toLowerCase().contains("usessl=false"));
		assertFalse(url.toLowerCase().contains("usessl=true"));
	}
}
