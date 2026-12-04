package org.ssssssss.magicapi.core.interceptor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultAuthorizationInterceptorTest {

	@Test
	void refusesMutationsWhenCredentialsUnsetAndAnonymousDisallowed() {
		DefaultAuthorizationInterceptor interceptor = new DefaultAuthorizationInterceptor(null, null, false);
		assertFalse(interceptor.requireLogin());
		assertFalse(interceptor.allowVisit(null, null, Authorization.SAVE));
		assertFalse(interceptor.allowVisit(null, null, Authorization.DELETE));
		assertFalse(interceptor.allowVisit(null, null, Authorization.PUSH));
		assertFalse(interceptor.allowVisit(null, null, Authorization.UPLOAD));
		assertTrue(interceptor.allowVisit(null, null, Authorization.VIEW));
	}

	@Test
	void allowsMutationsWhenAllowAnonymousExplicit() {
		DefaultAuthorizationInterceptor interceptor = new DefaultAuthorizationInterceptor(null, null, true);
		assertFalse(interceptor.requireLogin());
		assertTrue(interceptor.allowVisit(null, null, Authorization.SAVE));
		assertTrue(interceptor.allowVisit(null, null, Authorization.PUSH));
	}

	@Test
	void requiresLoginWhenCredentialsConfigured() {
		DefaultAuthorizationInterceptor interceptor = new DefaultAuthorizationInterceptor("admin", "secret", false);
		assertTrue(interceptor.requireLogin());
		assertTrue(interceptor.allowVisit(null, null, Authorization.SAVE));
	}
}
