package org.ssssssss.magicapi.mcp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * MCP Server 配置（magic-api.mcp.*）。
 * <p>
 * 安全默认：关闭、拒绝匿名、路径白名单为空则不暴露任何工具。
 */
@ConfigurationProperties(prefix = "magic-api.mcp")
public class MagicMcpProperties {

	/**
	 * 是否启用 MCP Server。默认 false（需显式开启）。
	 */
	private boolean enabled = false;

	/**
	 * HTTP 基路径。SSE 在 {base-path}/sse，消息在 {base-path}/message，同步 JSON-RPC 在 {base-path}。
	 */
	private String basePath = "/magic/mcp";

	/**
	 * Bearer / X-Magic-Mcp-Token 校验用的共享密钥。生产环境务必配置。
	 */
	private String authToken = "";

	/**
	 * 是否允许无 token 访问。默认 false；仅本地调试可临时打开。
	 */
	private boolean allowAnonymous = false;

	/**
	 * 允许暴露为 tool 的路径 Ant 模式（相对 Magic API 前缀之后的路径，如 /demo/**）。
	 * 空列表 = 不暴露任何工具（fail-closed）。
	 */
	private List<String> pathAllowlist = new ArrayList<>();

	/**
	 * 允许的 HTTP 方法（大写）。空 = 不限制方法（仍受路径白名单约束）。
	 */
	private List<String> methodAllowlist = new ArrayList<>();

	/**
	 * tools/list 最多返回的工具数。
	 */
	private int maxTools = 100;

	/**
	 * MCP serverInfo.name
	 */
	private String serverName = "magic-api";

	/**
	 * MCP serverInfo.version
	 */
	private String serverVersion = "2.2.2";

	/**
	 * 声明的 MCP 协议版本。
	 */
	private String protocolVersion = "2024-11-05";

	/**
	 * SSE 连接超时（毫秒）。0 表示不超时。
	 */
	private long sseTimeoutMs = 0L;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getBasePath() {
		return basePath;
	}

	public void setBasePath(String basePath) {
		this.basePath = basePath;
	}

	public String getAuthToken() {
		return authToken;
	}

	public void setAuthToken(String authToken) {
		this.authToken = authToken;
	}

	public boolean isAllowAnonymous() {
		return allowAnonymous;
	}

	public void setAllowAnonymous(boolean allowAnonymous) {
		this.allowAnonymous = allowAnonymous;
	}

	public List<String> getPathAllowlist() {
		return pathAllowlist;
	}

	public void setPathAllowlist(List<String> pathAllowlist) {
		this.pathAllowlist = pathAllowlist != null ? pathAllowlist : new ArrayList<>();
	}

	public List<String> getMethodAllowlist() {
		return methodAllowlist;
	}

	public void setMethodAllowlist(List<String> methodAllowlist) {
		this.methodAllowlist = methodAllowlist != null ? methodAllowlist : new ArrayList<>();
	}

	public int getMaxTools() {
		return maxTools;
	}

	public void setMaxTools(int maxTools) {
		this.maxTools = maxTools;
	}

	public String getServerName() {
		return serverName;
	}

	public void setServerName(String serverName) {
		this.serverName = serverName;
	}

	public String getServerVersion() {
		return serverVersion;
	}

	public void setServerVersion(String serverVersion) {
		this.serverVersion = serverVersion;
	}

	public String getProtocolVersion() {
		return protocolVersion;
	}

	public void setProtocolVersion(String protocolVersion) {
		this.protocolVersion = protocolVersion;
	}

	public long getSseTimeoutMs() {
		return sseTimeoutMs;
	}

	public void setSseTimeoutMs(long sseTimeoutMs) {
		this.sseTimeoutMs = sseTimeoutMs;
	}

	/**
	 * 是否需要校验 token（未允许匿名且配置了 token，或未允许匿名）。
	 */
	public boolean isAuthRequired() {
		return !allowAnonymous;
	}
}
