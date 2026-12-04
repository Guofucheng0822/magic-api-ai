package org.ssssssss.magicapi.datasource.web;

import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.ssssssss.magicapi.core.annotation.Valid;
import org.ssssssss.magicapi.core.config.MagicConfiguration;
import org.ssssssss.magicapi.core.interceptor.Authorization;
import org.ssssssss.magicapi.core.model.JsonBean;
import org.ssssssss.magicapi.core.web.MagicController;
import org.ssssssss.magicapi.core.web.MagicExceptionHandler;
import org.ssssssss.magicapi.datasource.model.DataSourceInfo;
import org.ssssssss.magicapi.utils.JdbcUtils;

import java.sql.Connection;

public class MagicDataSourceController extends MagicController implements MagicExceptionHandler {

	public MagicDataSourceController(MagicConfiguration configuration) {
		super(configuration);
	}

	/**
	 * Test a JDBC connection. Requires login + SAVE authorization when security credentials are configured;
	 * when credentials are unset, fail-closed unless {@code magic-api.security.allow-anonymous=true}.
	 *
	 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/140">upstream #140</a>
	 */
	@RequestMapping("/datasource/jdbc/test")
	@ResponseBody
	@Valid(authorization = Authorization.SAVE, readonly = false)
	public JsonBean<String> test(@RequestBody DataSourceInfo properties) {
		try {
			Connection connection = JdbcUtils.getConnection(properties.getDriverClassName(), properties.getUrl(), properties.getUsername(), properties.getPassword());
			JdbcUtils.close(connection);
		} catch (Exception e) {
			return new JsonBean<>(e.getMessage());
		}
		return new JsonBean<>("ok");
	}
}
