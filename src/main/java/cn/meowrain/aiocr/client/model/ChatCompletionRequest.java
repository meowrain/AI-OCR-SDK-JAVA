package cn.meowrain.aiocr.client.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Request object for the chat completion API.
 * 聊天补全 API 的请求对象。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatCompletionRequest {
    /**
     * The ID of the model to use.
     * 使用的模型 ID。
     */
    private String model;

    /**
     * A list of messages comprising the chat conversation.
     * 包含聊天对话的消息列表。
     */
    private List<ChatCompletionMessage> messages;

    /**
     * What sampling temperature to use, between 0 and 2.
     * 使用什么采样温度，介于 0 到 2 之间。
     */
    private Double temperature;
    
    /**
     * The maximum number of tokens to generate in the chat completion.
     * 聊天补全中生成的最大 token 数。
     */
    @JsonProperty("max_tokens")
    private Integer maxTokens;
    
    /**
     * If set, partial message deltas will be sent as server-sent events.
     * 如果设置，部分消息增量将作为服务器发送事件（SSE）发送。
     */
    private Boolean stream;

    /**
     * Default constructor for Jackson.
     * Jackson 的默认构造函数。
     */
    public ChatCompletionRequest() {
    }

    /**
     * All-args constructor.
     * 全参构造函数。
     */
    public ChatCompletionRequest(String model, List<ChatCompletionMessage> messages, Double temperature, Integer maxTokens, Boolean stream) {
        this.model = model;
        this.messages = messages;
        this.temperature = temperature;
        this.maxTokens = maxTokens;
        this.stream = stream;
    }

    /**
     * Static method to get a new Builder instance.
     * 获取新 Builder 实例的静态方法。
     */
    public static Builder builder() {
        return new Builder();
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<ChatCompletionMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<ChatCompletionMessage> messages) {
        this.messages = messages;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(Integer maxTokens) {
        this.maxTokens = maxTokens;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    /**
     * Builder class for ChatCompletionRequest.
     * ChatCompletionRequest 的构建器类。
     */
    public static class Builder {
        private String model;
        private List<ChatCompletionMessage> messages;
        private Double temperature;
        private Integer maxTokens;
        private Boolean stream;

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder messages(List<ChatCompletionMessage> messages) {
            this.messages = messages;
            return this;
        }

        public Builder temperature(Double temperature) {
            this.temperature = temperature;
            return this;
        }

        public Builder maxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder stream(Boolean stream) {
            this.stream = stream;
            return this;
        }

        /**
         * Builds the ChatCompletionRequest instance.
         * 构建 ChatCompletionRequest 实例。
         */
        public ChatCompletionRequest build() {
            return new ChatCompletionRequest(model, messages, temperature, maxTokens, stream);
        }
    }
}
