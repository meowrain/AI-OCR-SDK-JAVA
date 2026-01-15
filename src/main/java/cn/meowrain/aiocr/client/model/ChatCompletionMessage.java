package cn.meowrain.aiocr.client.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents a single message in a chat completion request or response.
 * 表示聊天补全请求或响应中的单个消息。
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChatCompletionMessage {
    /**
     * The role of the message author (e.g., system, user, assistant).
     * 消息作者的角色（例如：system, user, assistant）。
     */
    private String role;
    
    /**
     * The contents of the message. Can be a simple String or a List of ContentParts for Vision.
     * 消息内容。可以是简单的 String，或者对于视觉模型是 ContentPart 的列表。
     */
    private Object content;
    
    /**
     * Optional field for reasoning/thought content returned by some models (like DeepSeek R1).
     * 可选字段，用于某些模型（如 DeepSeek R1）返回的推理/思考内容。
     */
    @JsonProperty("reasoning_content")
    private String reasoningContent;

    /**
     * Default constructor for Jackson.
     * Jackson 的默认构造函数。
     */
    public ChatCompletionMessage() {
    }

    /**
     * All-args constructor.
     * 全参构造函数。
     */
    public ChatCompletionMessage(String role, Object content, String reasoningContent) {
        this.role = role;
        this.content = content;
        this.reasoningContent = reasoningContent;
    }

    /**
     * Factory method to create a system message.
     * 创建系统消息的工厂方法。
     *
     * @param content The text content of the system message. (系统消息的文本内容)
     * @return A new ChatCompletionMessage instance. (一个新的 ChatCompletionMessage 实例)
     */
    public static ChatCompletionMessage system(String content) {
        return new ChatCompletionMessage("system", content, null);
    }

    /**
     * Factory method to create a user message.
     * 创建用户消息的工厂方法。
     *
     * @param content The content of the user message (can be String or List). (用户消息的内容，可以是 String 或 List)
     * @return A new ChatCompletionMessage instance. (一个新的 ChatCompletionMessage 实例)
     */
    public static ChatCompletionMessage user(Object content) {
        return new ChatCompletionMessage("user", content, null);
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public Object getContent() {
        return content;
    }

    public void setContent(Object content) {
        this.content = content;
    }

    public String getReasoningContent() {
        return reasoningContent;
    }

    public void setReasoningContent(String reasoningContent) {
        this.reasoningContent = reasoningContent;
    }
}
