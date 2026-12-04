package org.ssssssss.magicapi.ai.service;

import org.ssssssss.magicapi.datasource.model.MagicDynamicDataSource;

import javax.sql.DataSource;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Safe, non-secret datasource / pool reachability hints for {@code GET /ai/status}.
 * Never includes passwords, usernames, or JDBC URLs.
 */
public final class DatasourceStatusHints {

	public static final String RECONNECT_GUIDANCE =
			"长闲置或被 DB kill session 后连接池可能残留失效连接（upstream #114）。"
					+ "请为连接池开启借出校验：Druid 设 test-on-borrow=true + validation-query；"
					+ "HikariCP 设 connection-test-query（或依赖 JDBC4 isValid）并限制 max-lifetime。"
					+ "可用 GET /ai/status 的 datasources[].reachable 判断是否已恢复。";

	private static final int VALIDATION_TIMEOUT_SECONDS = 2;

	private static final int ERROR_MESSAGE_LIMIT = 160;

	private static final Pattern JDBC_URL = Pattern.compile("jdbc:[^\\s,;\"']+", Pattern.CASE_INSENSITIVE);

	private static final Pattern PASSWORD_ASSIGN =
			Pattern.compile("(?i)(password|pwd|passwd)\\s*[=:]\\s*[^\\s,;\"']+");

	private static final Pattern USER_ASSIGN =
			Pattern.compile("(?i)(user(name)?|uid)\\s*[=:]\\s*[^\\s,;\"']+");

	private DatasourceStatusHints() {
	}

	/**
	 * Enrichment map for {@code GET /ai/status}: {@code datasources}, counts, and reconnect guidance.
	 */
	public static Map<String, Object> summarize(MagicDynamicDataSource dynamicDataSource) {
		Map<String, Object> out = new LinkedHashMap<>();
		List<Map<String, Object>> rows = describe(dynamicDataSource);
		out.put("datasources", rows);
		int reachable = 0;
		for (Map<String, Object> row : rows) {
			if (Boolean.TRUE.equals(row.get("reachable"))) {
				reachable++;
			}
		}
		out.put("datasourceCount", rows.size());
		out.put("datasourcesReachable", reachable);
		out.put("datasourcesUnreachable", rows.size() - reachable);
		out.put("datasourcesHealthy", rows.isEmpty() || reachable == rows.size());
		out.put("reconnectGuidance", RECONNECT_GUIDANCE);
		return out;
	}

	public static List<Map<String, Object>> describe(MagicDynamicDataSource dynamicDataSource) {
		if (dynamicDataSource == null || dynamicDataSource.isEmpty()) {
			return Collections.emptyList();
		}
		Collection<MagicDynamicDataSource.DataSourceNode> nodes = dynamicDataSource.getDataSources();
		List<Map<String, Object>> rows = new ArrayList<>(nodes.size());
		for (MagicDynamicDataSource.DataSourceNode node : nodes) {
			rows.add(describeNode(node));
		}
		rows.sort((a, b) -> String.valueOf(a.get("key")).compareTo(String.valueOf(b.get("key"))));
		return rows;
	}

	static Map<String, Object> describeNode(MagicDynamicDataSource.DataSourceNode node) {
		Map<String, Object> row = new LinkedHashMap<>();
		String key = node.getKey();
		row.put("key", key == null || key.isEmpty() ? "default" : key);
		String name = node.getName();
		row.put("name", name == null || name.isEmpty() ? row.get("key") : name);

		DataSource dataSource = node.getDataSource();
		String poolType = resolvePoolType(dataSource);
		row.put("poolType", poolType);
		Map<String, Object> pool = readPoolStats(dataSource);
		if (!pool.isEmpty()) {
			row.put("pool", pool);
		}

		ProbeResult probe = probe(dataSource);
		row.put("reachable", probe.reachable);
		if (probe.errorClass != null) {
			row.put("errorClass", probe.errorClass);
		}
		if (probe.errorMessage != null) {
			row.put("error", probe.errorMessage);
		}
		if (!probe.reachable) {
			row.put("hint", "连接不可达或池内连接失效；检查 DB 存活，并启用 test-on-borrow / connection-test-query 后重试。");
		}
		return row;
	}

	static ProbeResult probe(DataSource dataSource) {
		if (dataSource == null) {
			return ProbeResult.failure("NullDataSource", "数据源未注册");
		}
		Connection connection = null;
		try {
			connection = dataSource.getConnection();
			if (connection == null) {
				return ProbeResult.failure("NullConnection", "getConnection 返回 null");
			}
			try {
				if (connection.isValid(VALIDATION_TIMEOUT_SECONDS)) {
					return ProbeResult.ok();
				}
				return ProbeResult.failure("InvalidConnection", "connection.isValid 返回 false（池内连接可能已失效）");
			} catch (AbstractMethodError | Exception ignored) {
				// Fall through to SELECT 1 for drivers without isValid.
			}
			try (Statement statement = connection.createStatement()) {
				try {
					statement.setQueryTimeout(VALIDATION_TIMEOUT_SECONDS);
				} catch (SQLException ignored) {
					// Some drivers reject setQueryTimeout; still attempt a cheap probe.
				}
				statement.execute("SELECT 1");
				return ProbeResult.ok();
			}
		} catch (Exception ex) {
			return ProbeResult.failure(ex.getClass().getSimpleName(), sanitizeMessage(ex.getMessage()));
		} finally {
			if (connection != null) {
				try {
					connection.close();
				} catch (SQLException ignored) {
					// ignore close errors on probe path
				}
			}
		}
	}

	static String resolvePoolType(DataSource dataSource) {
		if (dataSource == null) {
			return "unknown";
		}
		String simple = dataSource.getClass().getSimpleName();
		if (simple == null || simple.isEmpty()) {
			return "DataSource";
		}
		return simple;
	}

	static Map<String, Object> readPoolStats(DataSource dataSource) {
		if (dataSource == null) {
			return Collections.emptyMap();
		}
		String type = dataSource.getClass().getName();
		Map<String, Object> stats = new LinkedHashMap<>();
		if (type.contains("HikariDataSource") || type.contains("HikariPool")) {
			Object mx = invoke(dataSource, "getHikariPoolMXBean");
			if (mx != null) {
				putNumber(stats, "active", invoke(mx, "getActiveConnections"));
				putNumber(stats, "idle", invoke(mx, "getIdleConnections"));
				putNumber(stats, "total", invoke(mx, "getTotalConnections"));
				putNumber(stats, "waiting", invoke(mx, "getThreadsAwaitingConnection"));
			}
			putNumber(stats, "max", invoke(dataSource, "getMaximumPoolSize"));
			return stats;
		}
		if (type.contains("DruidDataSource")) {
			putNumber(stats, "active", invoke(dataSource, "getActiveCount"));
			putNumber(stats, "idle", invoke(dataSource, "getPoolingCount"));
			putNumber(stats, "max", invoke(dataSource, "getMaxActive"));
			Object testOnBorrow = invoke(dataSource, "isTestOnBorrow");
			if (testOnBorrow instanceof Boolean) {
				stats.put("testOnBorrow", testOnBorrow);
			}
			return stats;
		}
		return stats;
	}

	static String sanitizeMessage(String message) {
		if (message == null) {
			return null;
		}
		String cleaned = JDBC_URL.matcher(message).replaceAll("[jdbc-url]");
		cleaned = PASSWORD_ASSIGN.matcher(cleaned).replaceAll("$1=[redacted]");
		cleaned = USER_ASSIGN.matcher(cleaned).replaceAll("$1=[redacted]");
		cleaned = cleaned.replaceAll("\\s+", " ").trim();
		if (cleaned.length() > ERROR_MESSAGE_LIMIT) {
			cleaned = cleaned.substring(0, ERROR_MESSAGE_LIMIT) + "…";
		}
		return cleaned.isEmpty() ? null : cleaned;
	}

	private static Object invoke(Object target, String methodName) {
		try {
			Method method = target.getClass().getMethod(methodName);
			return method.invoke(target);
		} catch (Exception ignored) {
			return null;
		}
	}

	private static void putNumber(Map<String, Object> stats, String key, Object value) {
		if (value instanceof Number) {
			stats.put(key, ((Number) value).intValue());
		}
	}

	static final class ProbeResult {
		final boolean reachable;
		final String errorClass;
		final String errorMessage;

		private ProbeResult(boolean reachable, String errorClass, String errorMessage) {
			this.reachable = reachable;
			this.errorClass = errorClass;
			this.errorMessage = errorMessage;
		}

		static ProbeResult ok() {
			return new ProbeResult(true, null, null);
		}

		static ProbeResult failure(String errorClass, String errorMessage) {
			return new ProbeResult(false, errorClass, errorMessage);
		}
	}
}
