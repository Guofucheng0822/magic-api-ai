package org.ssssssss.magicapi.utils;

import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Allowlist for JDBC {@code Class.forName(driver)} used by connection tests.
 *
 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/140">upstream #140</a>
 */
public final class JdbcDriverAllowlist {

	private static final Set<String> DEFAULT_DRIVERS = Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(
			"com.mysql.cj.jdbc.Driver",
			"com.mysql.jdbc.Driver",
			"org.mariadb.jdbc.Driver",
			"org.postgresql.Driver",
			"oracle.jdbc.OracleDriver",
			"oracle.jdbc.driver.OracleDriver",
			"com.microsoft.sqlserver.jdbc.SQLServerDriver",
			"net.sourceforge.jtds.jdbc.Driver",
			"org.h2.Driver",
			"org.hsqldb.jdbc.JDBCDriver",
			"org.hsqldb.jdbcDriver",
			"com.ibm.db2.jcc.DB2Driver",
			"org.sqlite.JDBC",
			"com.clickhouse.jdbc.ClickHouseDriver",
			"ru.yandex.clickhouse.ClickHouseDriver",
			"org.elasticsearch.xpack.sql.jdbc.EsDriver",
			"dm.jdbc.driver.DmDriver",
			"com.kingbase8.Driver",
			"com.oceanbase.jdbc.Driver"
	)));

	private static final Set<String> EXTRA_DRIVERS = ConcurrentHashMap.newKeySet();

	private JdbcDriverAllowlist() {
	}

	public static Set<String> defaultDrivers() {
		return DEFAULT_DRIVERS;
	}

	/**
	 * Replace extra (config-provided) drivers. Defaults are always included.
	 */
	public static void configureExtraDrivers(Collection<String> drivers) {
		EXTRA_DRIVERS.clear();
		if (drivers == null) {
			return;
		}
		for (String driver : drivers) {
			if (StringUtils.isNotBlank(driver)) {
				EXTRA_DRIVERS.add(normalize(driver));
			}
		}
	}

	public static boolean isAllowed(String driverClassName) {
		if (StringUtils.isBlank(driverClassName)) {
			return false;
		}
		String normalized = normalize(driverClassName);
		return DEFAULT_DRIVERS.contains(normalized) || EXTRA_DRIVERS.contains(normalized);
	}

	public static void assertAllowed(String driverClassName) {
		if (!isAllowed(driverClassName)) {
			throw new IllegalArgumentException("JDBC驱动不在允许列表中: " + driverClassName);
		}
	}

	private static String normalize(String driverClassName) {
		return driverClassName.trim();
	}

	/** Visible for tests. */
	static void clearExtraDrivers() {
		EXTRA_DRIVERS.clear();
	}

	static boolean looksLikeDriverClass(String driverClassName) {
		if (StringUtils.isBlank(driverClassName)) {
			return false;
		}
		String name = driverClassName.trim();
		if (name.indexOf('.') < 0) {
			return false;
		}
		// Reject obvious non-driver JDK classes commonly used in class-oracle probes.
		String lower = name.toLowerCase(Locale.ROOT);
		return !lower.startsWith("java.")
				&& !lower.startsWith("javax.")
				&& !lower.startsWith("jakarta.")
				&& !lower.startsWith("sun.")
				&& !lower.startsWith("com.sun.");
	}
}
