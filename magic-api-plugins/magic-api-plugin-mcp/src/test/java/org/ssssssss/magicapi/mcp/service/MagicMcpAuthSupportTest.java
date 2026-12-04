package org.ssssssss.magicapi.mcp.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.mcp.config.MagicMcpProperties;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MagicMcpAuthSupportTest {

	@Test
	void allowAnonymousSkipsToken() {
		MagicMcpProperties props = new MagicMcpProperties();
		props.setAllowAnonymous(true);
		assertTrue(MagicMcpAuthSupport.isAuthorized(props, null, null));
	}

	@Test
	void authRequiredWithoutTokenConfiguredDenies() {
		MagicMcpProperties props = new MagicMcpProperties();
		props.setAllowAnonymous(false);
		props.setAuthToken("");
		assertFalse(MagicMcpAuthSupport.isAuthorized(props, "Bearer secret", null));
	}

	@Test
	void bearerTokenAccepted() {
		MagicMcpProperties props = new MagicMcpProperties();
		props.setAllowAnonymous(false);
		props.setAuthToken("secret");
		assertTrue(MagicMcpAuthSupport.isAuthorized(props, "Bearer secret", null));
		assertTrue(MagicMcpAuthSupport.isAuthorized(props, "bearer secret", null));
		assertFalse(MagicMcpAuthSupport.isAuthorized(props, "Bearer wrong", null));
	}

	@Test
	void headerTokenAccepted() {
		MagicMcpProperties props = new MagicMcpProperties();
		props.setAllowAnonymous(false);
		props.setAuthToken("secret");
		assertTrue(MagicMcpAuthSupport.isAuthorized(props, null, "secret"));
		assertFalse(MagicMcpAuthSupport.isAuthorized(props, null, "nope"));
	}
}
