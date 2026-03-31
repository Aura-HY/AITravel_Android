package com.example.aitravelplanner.data.local.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 对话消息实体
 * 用于存储每一轮对话的历史记录
 */
@Entity(
    tableName = "conversation_messages",
    foreignKeys = @ForeignKey(
        entity = ConversationSession.class,
        parentColumns = "sessionId",
        childColumns = "sessionId",
        onDelete = ForeignKey.CASCADE
    ),
    indices = {@Index("sessionId")}
)
public class ConversationMessage {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String sessionId;           // 关联的会话ID
    private String role;                // 角色: user, assistant, system
    private String content;             // 消息内容
    private long timestamp;             // 时间戳

    // 提取的结构化信息（仅用户消息有）
    private String extractedJson;       // LLM提取的结构化JSON

    // 消息类型
    private String messageType;         // TEXT, QUESTION, CONFIRMATION, RESULT

    /**
     * 无参构造函数（Room使用）
     */
    public ConversationMessage() {
        this.timestamp = System.currentTimeMillis();
        this.messageType = "TEXT";
    }

    /**
     * 带参构造函数（代码中使用）
     */
    @Ignore
    public ConversationMessage(String sessionId, String role, String content) {
        this.sessionId = sessionId;
        this.role = role;
        this.content = content;
        this.timestamp = System.currentTimeMillis();
        this.messageType = "TEXT";
    }

    // Getters and Setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getExtractedJson() {
        return extractedJson;
    }

    public void setExtractedJson(String extractedJson) {
        this.extractedJson = extractedJson;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    /**
     * 创建用户消息
     */
    public static ConversationMessage createUserMessage(String sessionId, String content) {
        ConversationMessage msg = new ConversationMessage(sessionId, "user", content);
        return msg;
    }

    /**
     * 创建助手消息
     */
    public static ConversationMessage createAssistantMessage(String sessionId, String content) {
        ConversationMessage msg = new ConversationMessage(sessionId, "assistant", content);
        return msg;
    }

    /**
     * 创建系统消息
     */
    public static ConversationMessage createSystemMessage(String sessionId, String content) {
        ConversationMessage msg = new ConversationMessage(sessionId, "system", content);
        return msg;
    }
}
