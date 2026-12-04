package org.ssssssss.magicapi.utils;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.core.config.Push;
import org.ssssssss.magicapi.core.exception.MagicAPIException;

import java.net.InetAddress;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PushTargetValidatorTest {

	@Test
	void rejectsWhenAllowlistEmpty() {
		Push push = new Push();
		push.setHttpsOnly(true);
		MagicAPIException ex = assertThrows(MagicAPIException.class,
				() -> PushTargetValidator.validate("https://example.com/sync", push));
		assertTrue(ex.getMessage().contains("allowed-hosts"));
	}

	@Test
	void rejectsNonHttpsWhenHttpsOnly() {
		Push push = new Push();
		push.setAllowedHosts(Collections.singletonList("example.com"));
		push.setHttpsOnly(true);
		push.setAllowPrivateTargets(true);
		MagicAPIException ex = assertThrows(MagicAPIException.class,
				() -> PushTargetValidator.validate("http://example.com/sync", push));
		assertTrue(ex.getMessage().contains("HTTPS"));
	}

	@Test
	void rejectsHostNotOnAllowlist() {
		Push push = new Push();
		push.setAllowedHosts(Collections.singletonList("allowed.example"));
		push.setAllowPrivateTargets(true);
		MagicAPIException ex = assertThrows(MagicAPIException.class,
				() -> PushTargetValidator.validate("https://evil.example/sync", push));
		assertTrue(ex.getMessage().contains("允许列表"));
	}

	@Test
	void acceptsAllowedHttpsHostWhenPrivateAllowed() {
		Push push = new Push();
		push.setAllowedHosts(Collections.singletonList("example.com"));
		push.setHttpsOnly(true);
		push.setAllowPrivateTargets(true);
		assertDoesNotThrow(() -> PushTargetValidator.validate("https://example.com/_magic-api-sync", push));
	}

	@Test
	void blocksLoopbackAddresses() throws Exception {
		assertTrue(PushTargetValidator.isBlockedAddress(InetAddress.getByName("127.0.0.1")));
		assertTrue(PushTargetValidator.isBlockedAddress(InetAddress.getByName("10.0.0.1")));
		assertTrue(PushTargetValidator.isBlockedAddress(InetAddress.getByName("192.168.1.1")));
		assertTrue(PushTargetValidator.isBlockedAddress(InetAddress.getByName("169.254.169.254")));
	}
}
