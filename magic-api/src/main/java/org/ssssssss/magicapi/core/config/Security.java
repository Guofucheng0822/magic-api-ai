package org.ssssssss.magicapi.core.config;

import java.util.ArrayList;
import java.util.List;

/**
 * 安全配置
 *
 * @author mxd
 * @since 0.4.0
 */
public class Security {

	/**
	 * 登录用的用户名
	 */
	private String username;

	/**
	 * 登录用的密码
	 */
	private String password;

	/**
	 * When username/password are unset, mutating workbench APIs (SAVE/DELETE/PUSH/UPLOAD) are refused
	 * unless this flag is explicitly true. Local demos may opt in; production must not.
	 *
	 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/138">upstream #138</a>
	 */
	private boolean allowAnonymous = false;

	/**
	 * Extra JDBC driver class names permitted for {@code /datasource/jdbc/test} beyond the built-in allowlist.
	 *
	 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/140">upstream #140</a>
	 */
	private List<String> allowedJdbcDrivers = new ArrayList<>();

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public boolean isAllowAnonymous() {
		return allowAnonymous;
	}

	public void setAllowAnonymous(boolean allowAnonymous) {
		this.allowAnonymous = allowAnonymous;
	}

	public List<String> getAllowedJdbcDrivers() {
		return allowedJdbcDrivers;
	}

	public void setAllowedJdbcDrivers(List<String> allowedJdbcDrivers) {
		this.allowedJdbcDrivers = allowedJdbcDrivers == null ? new ArrayList<>() : allowedJdbcDrivers;
	}
}
