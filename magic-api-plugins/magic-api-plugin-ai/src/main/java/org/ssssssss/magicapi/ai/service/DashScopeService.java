package org.ssssssss.magicapi.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.ssssssss.magicapi.ai.model.AiChatMessage;
import org.ssssssss.magicapi.ai.model.AiChatRequest;
import org.ssssssss.magicapi.ai.model.AiChatResponse;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;

/**
 * 阿里百炼（DashScope）AI服务实现
 */
public class DashScopeService implements AiService {

    private static final Logger logger = LoggerFactory.getLogger(DashScopeService.class);

    private final String apiUrl;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final RestTemplate restTemplate;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;

    public DashScopeService(String apiUrl, String apiKey, String model) {
        this(apiUrl, apiKey, model, AiHttpSupport.DEFAULT_CONNECT_TIMEOUT_MS, AiHttpSupport.DEFAULT_READ_TIMEOUT_MS);
    }

    public DashScopeService(String apiUrl, String apiKey, String model, int connectTimeoutMs, int readTimeoutMs) {
        this.apiUrl = apiUrl != null && !apiUrl.isEmpty() ? apiUrl : "https://dashscope.aliyuncs.com/api/v1/services/aigc/text-generation/generation";
        this.apiKey = apiKey;
        this.model = model != null && !model.isEmpty() ? model : "qwen-turbo";
        this.connectTimeoutMs = connectTimeoutMs;
        this.readTimeoutMs = readTimeoutMs;
        this.restTemplate = AiHttpSupport.createRestTemplate(connectTimeoutMs, readTimeoutMs);
    }

    private ArrayNode buildMessages(AiChatRequest request) {
        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode systemMsg = messages.addObject();
        systemMsg.put("role", "system");
        systemMsg.put("content", buildSystemPrompt(request));
        if (request.getCurrentCode() != null && !request.getCurrentCode().trim().isEmpty()) {
            ObjectNode codeContextMsg = messages.addObject();
            codeContextMsg.put("role", "system");
            codeContextMsg.put("content", "当前编辑器中的代码：\n```magicscript\n" + request.getCurrentCode() + "\n```\n请在回答时结合以上代码上下文。");
        }
        List<AiChatMessage> history = request.getHistory();
        if (history != null) {
            for (AiChatMessage msg : history) {
                ObjectNode historyMsg = messages.addObject();
                historyMsg.put("role", msg.getRole());
                historyMsg.put("content", msg.getContent());
            }
        }
        ObjectNode userMsg = messages.addObject();
        userMsg.put("role", "user");
        userMsg.put("content", request.getMessage());
        return messages;
    }

    @Override
    public AiChatResponse chat(AiChatRequest request) {
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();

            requestBody.put("model", this.model);

            ObjectNode input = requestBody.putObject("input");
            ArrayNode messages = input.putArray("messages");

            // 系统提示词
            ObjectNode systemMsg = messages.addObject();
            systemMsg.put("role", "system");
            systemMsg.put("content", buildSystemPrompt(request));

            // 代码上下文
            if (request.getCurrentCode() != null && !request.getCurrentCode().trim().isEmpty()) {
                ObjectNode codeContextMsg = messages.addObject();
                codeContextMsg.put("role", "system");
                codeContextMsg.put("content", "当前编辑器中的代码：\n```magicscript\n" + request.getCurrentCode() + "\n```\n请在回答时结合以上代码上下文。");
            }

            // 历史消息
            List<AiChatMessage> history = request.getHistory();
            if (history != null) {
                for (AiChatMessage msg : history) {
                    ObjectNode historyMsg = messages.addObject();
                    historyMsg.put("role", msg.getRole());
                    historyMsg.put("content", msg.getContent());
                }
            }

            // 当前用户消息
            ObjectNode userMsg = messages.addObject();
            userMsg.put("role", "user");
            userMsg.put("content", request.getMessage());

            ObjectNode parameters = requestBody.putObject("parameters");
            parameters.put("result_format", "message");

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(apiUrl, entity, String.class);

            if (response.getStatusCodeValue() != 200) {
                logger.error("DashScope接口请求失败，状态码: {}", response.getStatusCodeValue());
                return new AiChatResponse("AI服务请求失败，状态码: " + response.getStatusCodeValue());
            }

            JsonNode responseJson = objectMapper.readTree(response.getBody());
            String content = responseJson
                    .path("output")
                    .path("choices")
                    .path(0)
                    .path("message")
                    .path("content")
                    .asText("");

            return new AiChatResponse(content);

        } catch (Exception e) {
            logger.error("DashScope服务调用异常", e);
            return new AiChatResponse("AI服务调用异常: " + e.getMessage());
        }
    }

    /**
     * Derive the OpenAI-compatible streaming completions URL from the configured api-url.
     * Compatible-mode hosts keep their scheme/host (and optional path prefix); native
     * generation URLs map onto {@code .../compatible-mode/v1/chat/completions} on the same host.
     */
    static String resolveStreamUrl(String configuredApiUrl) {
        String fallback = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
        if (configuredApiUrl == null || configuredApiUrl.trim().isEmpty()) {
            return fallback;
        }
        String url = configuredApiUrl.trim().replaceAll("/+$", "");
        String lower = url.toLowerCase();
        if (lower.contains("/compatible-mode/")) {
            if (lower.endsWith("/chat/completions")) {
                return url;
            }
            if (lower.endsWith("/v1")) {
                return url + "/chat/completions";
            }
            int idx = lower.indexOf("/compatible-mode/");
            String prefix = url.substring(0, idx + "/compatible-mode".length());
            return prefix + "/v1/chat/completions";
        }
        // Native DashScope generation API → same host compatible-mode completions
        try {
            URL parsed = new URL(url);
            String base = parsed.getProtocol() + "://" + parsed.getAuthority();
            return base + "/compatible-mode/v1/chat/completions";
        } catch (Exception e) {
            return fallback;
        }
    }

    @Override
    public void chatStream(AiChatRequest request, Consumer<String> onToken) {
        String streamUrl = resolveStreamUrl(apiUrl);
        try {
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", model);
            requestBody.put("stream", true);
            requestBody.set("messages", buildMessages(request));

            String jsonBody = objectMapper.writeValueAsString(requestBody);

            HttpURLConnection conn = (HttpURLConnection) new URL(streamUrl).openConnection();
            AiHttpSupport.applyTimeouts(conn, connectTimeoutMs, readTimeoutMs);
            conn.setRequestMethod("POST");
            conn.setDoOutput(true);
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setRequestProperty("Accept", "text/event-stream");

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("data: ")) {
                        String data = line.substring(6).trim();
                        if ("[DONE]".equals(data)) {
                            break;
                        }
                        JsonNode chunk = objectMapper.readTree(data);
                        String content = chunk.path("choices").path(0)
                                .path("delta").path("content").asText(null);
                        if (content != null) {
                            onToken.accept(content);
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.error("DashScope流式调用异常", e);
            onToken.accept("\n\nAI服务流式调用异常: " + e.getMessage());
        }
    }
}
