package cn.meowrain.aiocr.client;

import cn.meowrain.aiocr.client.model.ChatCompletionRequest;
import cn.meowrain.aiocr.client.model.ChatCompletionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;

import java.io.IOException;
import java.time.Duration;

/**
 * OpenAiClient is a low-level HTTP client for interacting with OpenAI-compatible APIs.
 * It handles request serialization, HTTP execution, and response deserialization.
 * <p>
 * OpenAiClient 是一个低级 HTTP 客户端，用于与兼容 OpenAI 的 API 进行交互。
 * 它负责请求序列化、HTTP 执行和响应反序列化。
 */
public class OpenAiClient {
    private final String apiKey;
    private final String baseUrl;
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    /**
     * Constructs a new OpenAiClient.
     * 构造一个新的 OpenAiClient。
     *
     * @param apiKey       The API key for authentication. (用于身份验证的 API 密钥)
     * @param baseUrl      The base URL of the API. (API 的基础 URL)
     * @param timeout      The network timeout duration. (网络超时时间)
     * @param objectMapper The Jackson ObjectMapper for JSON processing. (用于 JSON 处理的 Jackson ObjectMapper)
     */
    public OpenAiClient(String apiKey, String baseUrl, Duration timeout, ObjectMapper objectMapper) {
        this.apiKey = apiKey;
        this.baseUrl = normalizeBaseUrl(baseUrl);
        this.objectMapper = objectMapper != null ? objectMapper : new ObjectMapper();
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(timeout)
                .readTimeout(timeout)
                .writeTimeout(timeout)
                .build();
    }

    /**
     * Executes a chat completion request.
     * 执行聊天补全请求。
     *
     * @param request The chat completion request. (聊天补全请求)
     * @return The chat completion response. (聊天补全响应)
     * @throws RuntimeException if the request fails or returns an error status. (如果请求失败或返回错误状态，则抛出 RuntimeException)
     */
    public ChatCompletionResponse chatCompletion(ChatCompletionRequest request) {
        try {
            // Serialize request to JSON (将请求序列化为 JSON)
            String requestBody = objectMapper.writeValueAsString(request);
            String endpoint = baseUrl + "/chat/completions";

            // Build OkHttp Request (构建 OkHttp 请求)
            RequestBody body = RequestBody.create(requestBody, JSON);
            Request httpRequest = new Request.Builder()
                    .url(endpoint)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .post(body)
                    .build();

            // Execute Request (执行请求)
            try (Response response = httpClient.newCall(httpRequest).execute()) {
                if (!response.isSuccessful()) {
                    String errorBody = response.body() != null ? response.body().string() : "";
                    throw new RuntimeException("API Request failed with status " + response.code() + ": " + errorBody);
                }

                if (response.body() == null) {
                    throw new RuntimeException("API Response body is null (API 响应体为空)");
                }

                // Deserialize response from JSON (将响应从 JSON 反序列化)
                return objectMapper.readValue(response.body().string(), ChatCompletionResponse.class);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to execute chat completion request (执行聊天补全请求失败)", e);
        }
    }

    /**
     * Normalizes the base URL by removing the trailing slash if present.
     * 通过移除末尾斜杠（如果存在）来规范化基础 URL。
     *
     * @param baseUrl The raw base URL. (原始基础 URL)
     * @return The normalized base URL. (规范化后的基础 URL)
     */
    private String normalizeBaseUrl(String baseUrl) {
        if (baseUrl == null) return "";
        String url = baseUrl.trim();
        if (url.endsWith("/")) {
            return url.substring(0, url.length() - 1);
        }
        return url;
    }
}
