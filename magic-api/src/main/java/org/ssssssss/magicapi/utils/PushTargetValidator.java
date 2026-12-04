package org.ssssssss.magicapi.utils;

import org.apache.commons.lang3.StringUtils;
import org.ssssssss.magicapi.core.config.Push;
import org.ssssssss.magicapi.core.exception.MagicAPIException;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Locale;

/**
 * Validates outbound {@code /push} targets against HTTPS / host allowlist / private-IP rules.
 *
 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/139">upstream #139</a>
 */
public final class PushTargetValidator {

	private PushTargetValidator() {
	}

	public static void validate(String target, Push push) {
		if (StringUtils.isBlank(target)) {
			throw new MagicAPIException("推送目标不能为空");
		}
		Push config = push == null ? new Push() : push;
		URI uri;
		try {
			uri = new URI(target.trim());
		} catch (URISyntaxException e) {
			throw new MagicAPIException("推送目标不是合法 URL");
		}
		String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
		if (config.isHttpsOnly()) {
			if (!"https".equals(scheme)) {
				throw new MagicAPIException("推送目标仅允许 HTTPS");
			}
		} else if (!"https".equals(scheme) && !"http".equals(scheme)) {
			throw new MagicAPIException("推送目标仅允许 HTTP/HTTPS");
		}
		if (uri.getHost() == null || StringUtils.isBlank(uri.getHost())) {
			throw new MagicAPIException("推送目标缺少主机名");
		}
		if (uri.getUserInfo() != null) {
			throw new MagicAPIException("推送目标不允许携带用户信息");
		}
		String host = uri.getHost().toLowerCase(Locale.ROOT);
		List<String> allowed = config.getAllowedHosts();
		if (allowed == null || allowed.isEmpty()) {
			throw new MagicAPIException("未配置 magic-api.push.allowed-hosts，已拒绝出站推送");
		}
		boolean hostAllowed = allowed.stream()
				.filter(StringUtils::isNotBlank)
				.map(h -> h.trim().toLowerCase(Locale.ROOT))
				.anyMatch(host::equals);
		if (!hostAllowed) {
			throw new MagicAPIException("推送目标不在允许列表中");
		}
		if (!config.isAllowPrivateTargets()) {
			rejectPrivateOrMetadata(host);
		}
	}

	static void rejectPrivateOrMetadata(String host) {
		InetAddress[] addresses;
		try {
			addresses = InetAddress.getAllByName(host);
		} catch (UnknownHostException e) {
			throw new MagicAPIException("无法解析推送目标主机名");
		}
		for (InetAddress address : addresses) {
			if (isBlockedAddress(address)) {
				throw new MagicAPIException("推送目标解析到不允许的地址");
			}
		}
	}

	static boolean isBlockedAddress(InetAddress address) {
		if (address.isAnyLocalAddress()
				|| address.isLoopbackAddress()
				|| address.isLinkLocalAddress()
				|| address.isSiteLocalAddress()
				|| address.isMulticastAddress()) {
			return true;
		}
		byte[] bytes = address.getAddress();
		// IPv4 metadata / CGNAT-ish ranges commonly abused for SSRF
		if (bytes.length == 4) {
			int b0 = bytes[0] & 0xff;
			int b1 = bytes[1] & 0xff;
			// 169.254.0.0/16 already covered by link-local; keep explicit cloud metadata
			if (b0 == 169 && b1 == 254) {
				return true;
			}
			// 100.64.0.0/10 shared address space
			if (b0 == 100 && b1 >= 64 && b1 <= 127) {
				return true;
			}
			// 0.0.0.0/8
			if (b0 == 0) {
				return true;
			}
		}
		return false;
	}
}
