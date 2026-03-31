package com.example.aitravelplanner.model;

/**
 * 时钟历史记录项
 * 用于在时钟界面上展示单个问答记录
 */
public class ClockHistoryItem {

    public enum Type {
        TRAVEL_PLAN,      // 旅游规划
        WEATHER_QUERY,    // 天气查询
        OTHER             // 其他
    }

    private long id;              // 记录ID
    private String sessionId;     // 会话ID
    private String question;      // 用户问题
    private String answer;        // 系统回答
    private long timestamp;       // 时间戳
    private Type type;            // 类型
    private String destination;   // 目的地（如果是旅游规划）
    private String summary;       // 摘要

    public ClockHistoryItem() {
    }

    public ClockHistoryItem(long id, String question, String answer, long timestamp, Type type) {
        this.id = id;
        this.question = question;
        this.answer = answer;
        this.timestamp = timestamp;
        this.type = type;
    }

    /**
     * 获取小时（用于时钟定位）
     */
    public int getHour() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        return cal.get(java.util.Calendar.HOUR_OF_DAY);
    }

    /**
     * 获取分钟（用于时钟定位）
     */
    public int getMinute() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        return cal.get(java.util.Calendar.MINUTE);
    }

    /**
     * 获取简短显示文本（用于时钟上的标签）
     */
    public String getShortText() {
        if (summary != null && !summary.isEmpty()) {
            return summary.length() > 5 ? summary.substring(0, 5) + "..." : summary;
        }
        if (destination != null && !destination.isEmpty()) {
            return destination.length() > 5 ? destination.substring(0, 5) + "..." : destination;
        }
        if (question != null && !question.isEmpty()) {
            return question.length() > 5 ? question.substring(0, 5) + "..." : question;
        }
        return "";
    }

    /**
     * 获取格式化时间
     */
    public String getFormattedTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.CHINA);
        return sdf.format(new java.util.Date(timestamp));
    }

    /**
     * 获取格式化日期
     */
    public String getFormattedDate() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MM月dd日", java.util.Locale.CHINA);
        return sdf.format(new java.util.Date(timestamp));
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

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
