package org.ssssssss.magicapi.ai.service;

import org.junit.jupiter.api.Test;
import org.ssssssss.magicapi.datasource.model.MagicDynamicDataSource;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatasourceStatusHintsTest {

	@Test
	void summarizeEmptyWhenNoDataSources() {
		Map<String, Object> summary = DatasourceStatusHints.summarize(new MagicDynamicDataSource());
		assertEquals(0, summary.get("datasourceCount"));
		assertEquals(0, summary.get("datasourcesReachable"));
		assertEquals(0, summary.get("datasourcesUnreachable"));
		assertEquals(true, summary.get("datasourcesHealthy"));
		assertTrue(summary.get("reconnectGuidance").toString().contains("test-on-borrow"));
		assertTrue(((List<?>) summary.get("datasources")).isEmpty());
	}

	@Test
	void summarizeReportsReachableAndUnreachableWithoutSecrets() {
		MagicDynamicDataSource dynamic = new MagicDynamicDataSource();
		dynamic.put("ok", new StubDataSource(ProbeMode.IS_VALID_TRUE));
		dynamic.put("bad", new StubDataSource(ProbeMode.FAIL_CONNECT,
				new SQLException("Access denied for user=magic password=secret jdbc:mysql://10.0.0.8:3306/demo")));

		Map<String, Object> summary = DatasourceStatusHints.summarize(dynamic);
		assertEquals(2, summary.get("datasourceCount"));
		assertEquals(1, summary.get("datasourcesReachable"));
		assertEquals(1, summary.get("datasourcesUnreachable"));
		assertEquals(false, summary.get("datasourcesHealthy"));

		@SuppressWarnings("unchecked")
		List<Map<String, Object>> rows = (List<Map<String, Object>>) summary.get("datasources");
		assertEquals(2, rows.size());

		Map<String, Object> bad = rows.stream()
				.filter(r -> "bad".equals(r.get("key")))
				.findFirst()
				.orElseThrow(AssertionError::new);
		assertEquals(false, bad.get("reachable"));
		assertEquals("SQLException", bad.get("errorClass"));
		String error = String.valueOf(bad.get("error"));
		assertFalse(error.contains("secret"));
		assertFalse(error.contains("jdbc:mysql"));
		assertTrue(error.contains("[redacted]") || error.contains("[jdbc-url]"));
		assertTrue(String.valueOf(bad.get("hint")).contains("test-on-borrow"));

		Map<String, Object> ok = rows.stream()
				.filter(r -> "ok".equals(r.get("key")))
				.findFirst()
				.orElseThrow(AssertionError::new);
		assertEquals(true, ok.get("reachable"));
		assertEquals("StubDataSource", ok.get("poolType"));
		assertFalse(ok.containsKey("error"));
	}

	@Test
	void isValidFalseMarkedUnreachable() {
		MagicDynamicDataSource dynamic = new MagicDynamicDataSource();
		dynamic.put("stale", new StubDataSource(ProbeMode.IS_VALID_FALSE));
		Map<String, Object> summary = DatasourceStatusHints.summarize(dynamic);
		assertEquals(false, summary.get("datasourcesHealthy"));
		@SuppressWarnings("unchecked")
		List<Map<String, Object>> rows = (List<Map<String, Object>>) summary.get("datasources");
		assertEquals(false, rows.get(0).get("reachable"));
		assertEquals("InvalidConnection", rows.get(0).get("errorClass"));
	}

	@Test
	void defaultKeyNormalized() {
		MagicDynamicDataSource dynamic = new MagicDynamicDataSource();
		dynamic.put(null, new StubDataSource(ProbeMode.IS_VALID_TRUE));
		List<Map<String, Object>> rows = DatasourceStatusHints.describe(dynamic);
		assertEquals(1, rows.size());
		assertEquals("default", rows.get(0).get("key"));
		assertEquals(true, rows.get(0).get("reachable"));
	}

	@Test
	void sanitizeStripsJdbcUrlAndCredentials() {
		String cleaned = DatasourceStatusHints.sanitizeMessage(
				"Cannot connect jdbc:mysql://db.internal:3306/app?user=root&password=hunter2 for user=root");
		assertFalse(cleaned.contains("hunter2"));
		assertFalse(cleaned.contains("jdbc:mysql"));
		assertTrue(cleaned.contains("[jdbc-url]") || cleaned.contains("[redacted]"));
	}

	@Test
	void probeFallsBackWhenIsValidUnsupported() {
		DatasourceStatusHints.ProbeResult result =
				DatasourceStatusHints.probe(new StubDataSource(ProbeMode.SELECT_FALLBACK));
		assertTrue(result.reachable);
	}

	private enum ProbeMode {
		IS_VALID_TRUE,
		IS_VALID_FALSE,
		SELECT_FALLBACK,
		FAIL_CONNECT
	}

	private static final class StubDataSource implements DataSource {
		private final ProbeMode mode;
		private final SQLException onConnect;

		StubDataSource(ProbeMode mode) {
			this(mode, null);
		}

		StubDataSource(ProbeMode mode, SQLException onConnect) {
			this.mode = mode;
			this.onConnect = onConnect;
		}

		@Override
		public Connection getConnection() throws SQLException {
			if (mode == ProbeMode.FAIL_CONNECT) {
				throw onConnect != null ? onConnect : new SQLException("connect failed");
			}
			return proxyConnection(mode);
		}

		@Override
		public Connection getConnection(String username, String password) throws SQLException {
			return getConnection();
		}

		@Override
		public <T> T unwrap(Class<T> iface) {
			return null;
		}

		@Override
		public boolean isWrapperFor(Class<?> iface) {
			return false;
		}

		@Override
		public PrintWriter getLogWriter() {
			return null;
		}

		@Override
		public void setLogWriter(PrintWriter out) {
		}

		@Override
		public void setLoginTimeout(int seconds) {
		}

		@Override
		public int getLoginTimeout() {
			return 0;
		}

		@Override
		public Logger getParentLogger() throws SQLFeatureNotSupportedException {
			throw new SQLFeatureNotSupportedException();
		}
	}

	private static Connection proxyConnection(ProbeMode mode) {
		return (Connection) Proxy.newProxyInstance(
				Connection.class.getClassLoader(),
				new Class<?>[]{Connection.class},
				(proxy, method, args) -> {
					String name = method.getName();
					if ("isValid".equals(name)) {
						if (mode == ProbeMode.SELECT_FALLBACK) {
							throw new SQLException("isValid unsupported");
						}
						return mode == ProbeMode.IS_VALID_TRUE;
					}
					if ("createStatement".equals(name)) {
						return proxyStatement();
					}
					if ("close".equals(name) || "clearWarnings".equals(name)) {
						return null;
					}
					if ("isClosed".equals(name) || "isReadOnly".equals(name) || "getAutoCommit".equals(name)) {
						return false;
					}
					if ("getTransactionIsolation".equals(name) || "getHoldability".equals(name)
							|| "getNetworkTimeout".equals(name)) {
						return 0;
					}
					if ("unwrap".equals(name)) {
						return null;
					}
					if ("isWrapperFor".equals(name)) {
						return false;
					}
					Class<?> returnType = method.getReturnType();
					if (returnType == void.class) {
						return null;
					}
					if (returnType == boolean.class) {
						return false;
					}
					if (returnType == int.class) {
						return 0;
					}
					return null;
				});
	}

	private static Statement proxyStatement() {
		return (Statement) Proxy.newProxyInstance(
				Statement.class.getClassLoader(),
				new Class<?>[]{Statement.class},
				(proxy, method, args) -> {
					String name = method.getName();
					if ("execute".equals(name) || "executeQuery".equals(name)) {
						return "executeQuery".equals(name) ? null : false;
					}
					if ("close".equals(name) || "setQueryTimeout".equals(name) || "clearWarnings".equals(name)
							|| "cancel".equals(name) || "clearBatch".equals(name)) {
						return null;
					}
					Class<?> returnType = method.getReturnType();
					if (returnType == void.class) {
						return null;
					}
					if (returnType == boolean.class) {
						return false;
					}
					if (returnType == int.class) {
						return 0;
					}
					if (returnType == int[].class) {
						return new int[0];
					}
					return null;
				});
	}
}
