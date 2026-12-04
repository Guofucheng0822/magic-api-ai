package org.ssssssss.magicapi.doris;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DorisPluginConfigurationTest {

	@Test
	void defaultsUseSslTrueWhenMissing() {
		String url = DorisPluginConfiguration.jdbcUrl("127.0.0.1:9030", "demo");
		assertTrue(url.toLowerCase().contains("usessl=true"));
		assertFalse(url.toLowerCase().contains("usessl=false"));
	}

	@Test
	void respectsExplicitUseSslFalse() {
		String url = DorisPluginConfiguration.jdbcUrl("127.0.0.1:9030", "demo", false);
		assertTrue(url.toLowerCase().contains("usessl=false"));
	}

	@Test
	void preservesUseSslAlreadyInAddress() {
		String url = DorisPluginConfiguration.jdbcUrl("jdbc:mysql://127.0.0.1:9030/demo?useSSL=false", "", true);
		assertTrue(url.toLowerCase().contains("usessl=false"));
		assertFalse(url.toLowerCase().contains("usessl=true"));
	}
}
