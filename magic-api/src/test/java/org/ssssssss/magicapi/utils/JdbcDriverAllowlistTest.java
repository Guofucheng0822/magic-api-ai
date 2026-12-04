package org.ssssssss.magicapi.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JdbcDriverAllowlistTest {

	@AfterEach
	void reset() {
		JdbcDriverAllowlist.clearExtraDrivers();
	}

	@Test
	void allowsKnownDrivers() {
		assertTrue(JdbcDriverAllowlist.isAllowed("org.h2.Driver"));
		assertTrue(JdbcDriverAllowlist.isAllowed("com.mysql.cj.jdbc.Driver"));
		assertTrue(JdbcDriverAllowlist.isAllowed("org.postgresql.Driver"));
		assertTrue(JdbcDriverAllowlist.isAllowed("com.clickhouse.jdbc.ClickHouseDriver"));
	}

	@Test
	void rejectsArbitraryClasses() {
		assertFalse(JdbcDriverAllowlist.isAllowed("com.sun.rowset.JdbcRowSetImpl"));
		assertFalse(JdbcDriverAllowlist.isAllowed("java.lang.Runtime"));
		assertFalse(JdbcDriverAllowlist.isAllowed("com.example.NoSuchDriver"));
		assertThrows(IllegalArgumentException.class,
				() -> JdbcDriverAllowlist.assertAllowed("com.sun.rowset.JdbcRowSetImpl"));
	}

	@Test
	void acceptsConfiguredExtraDrivers() {
		JdbcDriverAllowlist.configureExtraDrivers(Collections.singletonList("com.example.CustomDriver"));
		assertDoesNotThrow(() -> JdbcDriverAllowlist.assertAllowed("com.example.CustomDriver"));
		assertTrue(JdbcDriverAllowlist.isAllowed("com.example.CustomDriver"));
	}
}
