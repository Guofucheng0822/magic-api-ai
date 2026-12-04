package org.ssssssss.magicapi.core.config;

import java.util.ArrayList;
import java.util.List;

/**
 * Outbound remote-push hardening (SSRF defenses for {@code /push}).
 *
 * @see <a href="https://github.com/ssssssss-team/magic-api/issues/139">upstream #139</a>
 */
public class Push {

	/**
	 * When true (default), only {@code https://} push targets are accepted.
	 */
	private boolean httpsOnly = true;

	/**
	 * Allowed destination hostnames (exact match, case-insensitive). Empty means outbound push is disabled.
	 */
	private List<String> allowedHosts = new ArrayList<>();

	/**
	 * When false (default), resolved addresses that are loopback / link-local / site-local / metadata are rejected.
	 */
	private boolean allowPrivateTargets = false;

	public boolean isHttpsOnly() {
		return httpsOnly;
	}

	public void setHttpsOnly(boolean httpsOnly) {
		this.httpsOnly = httpsOnly;
	}

	public List<String> getAllowedHosts() {
		return allowedHosts;
	}

	public void setAllowedHosts(List<String> allowedHosts) {
		this.allowedHosts = allowedHosts == null ? new ArrayList<>() : allowedHosts;
	}

	public boolean isAllowPrivateTargets() {
		return allowPrivateTargets;
	}

	public void setAllowPrivateTargets(boolean allowPrivateTargets) {
		this.allowPrivateTargets = allowPrivateTargets;
	}
}
