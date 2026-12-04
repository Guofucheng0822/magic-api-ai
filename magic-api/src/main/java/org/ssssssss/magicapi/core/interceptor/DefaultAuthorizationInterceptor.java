package org.ssssssss.magicapi.core.interceptor;

import org.ssssssss.magicapi.core.context.MagicUser;
import org.ssssssss.magicapi.core.exception.MagicLoginException;
import org.ssssssss.magicapi.core.model.Group;
import org.ssssssss.magicapi.core.model.MagicEntity;
import org.ssssssss.magicapi.core.servlet.MagicHttpServletRequest;
import org.ssssssss.magicapi.utils.MD5Utils;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

/**
 * 默认UI鉴权实现
 *
 * @author mxd
 */
public class DefaultAuthorizationInterceptor implements AuthorizationInterceptor {

	/**
	 * Workbench mutations that must not stay open when login credentials are unset
	 * (unless {@code magic-api.security.allow-anonymous=true}).
	 *
	 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/138">upstream #138</a>
	 */
	private static final Set<Authorization> MUTATING_AUTHORIZATIONS = EnumSet.of(
			Authorization.SAVE,
			Authorization.DELETE,
			Authorization.PUSH,
			Authorization.UPLOAD
	);

	private final boolean requireLogin;
	private final boolean allowAnonymous;
	private String validToken;
	private MagicUser configMagicUser;

	public DefaultAuthorizationInterceptor(String username, String password) {
		this(username, password, false);
	}

	public DefaultAuthorizationInterceptor(String username, String password, boolean allowAnonymous) {
		this.allowAnonymous = allowAnonymous;
		if (this.requireLogin = username != null && password != null) {
			this.validToken = MD5Utils.encrypt(String.format("%s||%s", username, password));
			this.configMagicUser = new MagicUser(username, username, this.validToken);
		}
	}

	@Override
	public boolean requireLogin() {
		return this.requireLogin;
	}

	public boolean isAllowAnonymous() {
		return allowAnonymous;
	}

	@Override
	public MagicUser getUserByToken(String token) throws MagicLoginException {
		if (requireLogin && Objects.equals(validToken, token)) {
			return configMagicUser;
		}
		throw new MagicLoginException("token无效");
	}

	@Override
	public MagicUser login(String username, String password) throws MagicLoginException {
		if (requireLogin && Objects.equals(MD5Utils.encrypt(String.format("%s||%s", username, password)), this.validToken)) {
			return configMagicUser;
		}
		throw new MagicLoginException("用户名或密码不正确");
	}

	@Override
	public boolean allowVisit(MagicUser magicUser, MagicHttpServletRequest request, Authorization authorization) {
		if (authorization != null && isAnonymousMutationBlocked(authorization)) {
			return false;
		}
		return true;
	}

	@Override
	public boolean allowVisit(MagicUser magicUser, MagicHttpServletRequest request, Authorization authorization, MagicEntity entity) {
		return allowVisit(magicUser, request, authorization);
	}

	@Override
	public boolean allowVisit(MagicUser magicUser, MagicHttpServletRequest request, Authorization authorization, Group group) {
		return allowVisit(magicUser, request, authorization);
	}

	private boolean isAnonymousMutationBlocked(Authorization authorization) {
		return !requireLogin && !allowAnonymous && MUTATING_AUTHORIZATIONS.contains(authorization);
	}
}
