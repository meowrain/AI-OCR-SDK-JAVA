package cn.meowrain.aiocr;

import cn.meowrain.aiocr.client.OpenAiClient;
import cn.meowrain.aiocr.client.model.ChatCompletionMessage;
import cn.meowrain.aiocr.client.model.ChatCompletionRequest;
import cn.meowrain.aiocr.client.model.ChatCompletionResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AiOcrClient is the main entry point for the AI OCR library.
 * It provides methods to perform OCR/Vision analysis on images using AI models.
 * <p>
 * AiOcrClient 是 AI OCR 库的主要入口点。
 * 它提供了使用 AI 模型对图像进行 OCR/视觉分析的方法。
 */
public class AiOcrClient {

    private final OpenAiClient openAiClient;
    private final String model;

    /**
     * Default system prompt if none is provided.
     * 如果未提供，则使用默认的系统提示词。
     */
    private static final String DEFAULT_SYSTEM_PROMPT = "You are a helpful assistant designed to extract information from images.";

    /**
     * Private constructor used by the Builder.
     * 由 Builder 使用的私有构造函数。
     */
    private AiOcrClient(Builder builder) {
        ObjectMapper objectMapper = new ObjectMapper();
        this.model = builder.model;
        this.openAiClient = new OpenAiClient(
                builder.apiKey,
                builder.baseUrl,
                builder.timeout,
                objectMapper
        );
    }

    /**
     * Builder class for AiOcrClient.
     * AiOcrClient 的构建器类。
     */
    public static class Builder {
        private String apiKey;
        private String baseUrl = "https://open.bigmodel.cn/api/paas/v4/";
        private String model = "glm-4.6v-flash";
        private Duration timeout = Duration.ofSeconds(60);

        /**
         * Sets the API Key for authentication.
         * 设置用于身份验证的 API Key。
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * Sets the base URL for the AI API.
         * 设置 AI API 的基础 URL。
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * Sets the model to be used for analysis.
         * 设置用于分析的模型。
         */
        public Builder model(String model) {
            this.model = model;
            return this;
        }

        /**
         * Sets the network timeout duration.
         * 设置网络超时时间。
         */
        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        /**
         * Builds and returns an AiOcrClient instance.
         * 构建并返回一个 AiOcrClient 实例。
         */
        public AiOcrClient build() {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                throw new IllegalArgumentException("API Key must be provided (必须提供 API Key)");
            }
            return new AiOcrClient(this);
        }
    }

    /**
     * Perform OCR/Vision analysis on an image using the default system prompt.
     * 使用默认系统提示词对图像进行 OCR/视觉分析。
     *
     * @param imageUrl The URL of the image to analyze. (待分析图像的 URL)
     * @param prompt   The instructions for what to extract or analyze. (提取或分析的指令)
     * @return The raw string response from the AI. (AI 返回的原始字符串响应)
     */
    public String ocr(String imageUrl, String prompt) {
        return ocr(imageUrl, prompt, DEFAULT_SYSTEM_PROMPT);
    }

    /**
     * Perform OCR/Vision analysis on an image with a custom system prompt.
     * 使用自定义系统提示词对图像进行 OCR/视觉分析。
     *
     * @param imageUrl     The URL of the image to analyze. (待分析图像的 URL)
     * @param prompt       The instructions for what to extract or analyze. (提取或分析的指令)
     * @param systemPrompt The system instructions (context) for the AI. (AI 的系统指令/上下文)
     * @return The raw string response from the AI. (AI 返回的原始字符串响应)
     */
    public String ocr(String imageUrl, String prompt, String systemPrompt) {
        List<ChatCompletionMessage> messages = new ArrayList<>();

        // System Message (系统消息)
        ChatCompletionMessage systemMsg = new ChatCompletionMessage();
        systemMsg.setRole("system");
        systemMsg.setContent(systemPrompt != null ? systemPrompt : DEFAULT_SYSTEM_PROMPT);
        messages.add(systemMsg);

        // User Message with Vision Content (带有视觉内容的开发人员/用户消息)
        List<Map<String, Object>> contentList = new ArrayList<>();

        // Image part (图像部分)
        Map<String, Object> imagePart = new LinkedHashMap<>();
        imagePart.put("type", "image_url");
        Map<String, String> imageUrlMap = new LinkedHashMap<>();
        imageUrlMap.put("url", imageUrl);
        imagePart.put("image_url", imageUrlMap);
        contentList.add(imagePart);

        // Text part (文本部分)
        Map<String, Object> textPart = new LinkedHashMap<>();
        textPart.put("type", "text");
        textPart.put("text", prompt);
        contentList.add(textPart);

        ChatCompletionMessage userMsg = new ChatCompletionMessage();
        userMsg.setRole("user");
        userMsg.setContent(contentList);
        messages.add(userMsg);

        // Create Request (创建请求)
        ChatCompletionRequest request = new ChatCompletionRequest();
        request.setModel(this.model);
        request.setMessages(messages);
        request.setTemperature(0.0); // Low temperature for deterministic results (低随机性以获得确定的结果)

        // Execute Request (执行请求)
        ChatCompletionResponse response = openAiClient.chatCompletion(request);

        if (response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new IllegalStateException("Empty response from AI provider (AI 提供商返回空响应)");
        }

        // Extract and return result (提取并返回结果)
        Object contentObj = response.getChoices().get(0).getMessage().getContent();
        if (contentObj == null) {
            return "";
        }

        return contentObj.toString();
    }
}
