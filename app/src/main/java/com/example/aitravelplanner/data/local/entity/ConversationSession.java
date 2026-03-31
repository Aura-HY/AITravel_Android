package com.example.aitravelplanner.data.local.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * 对话会话实体
 * 用于存储会话级别的状态和元数据
 */
@Entity(
    tableName = "conversation_sessions",
    indices = {@Index(value = "sessionId", unique = true)}
)
public class ConversationSession {

    @PrimaryKey(autoGenerate = true)
    private long id;

    private String sessionId;           // 会话唯一标识
    private String status;              // 会话状态: ACTIVE, COMPLETED, ABANDONED
    private long createdAt;             // 创建时间戳
    private long updatedAt;             // 最后更新时间戳

    // 提取的结构化信息（JSON格式存储）
    private String destination;         // 目的地
    private Integer days;               // 天数
    private String travelMode;          // 出行方式
    private String startDate;           // 开始日期
    private Integer budget;             // 预算

    // 字段是否已确认
    private boolean destinationConfirmed;
    private boolean daysConfirmed;
    private boolean travelModeConfirmed;

    // 当前对话阶段
    private String currentStage;        // COLLECT_INFO, PLANNING, COMPLETED

    public ConversationSession() {
        this.status = "ACTIVE";
        this.currentStage = "COLLECT_INFO";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
        this.destinationConfirmed = false;
        this.daysConfirmed = false;
        this.travelModeConfirmed = false;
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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = System.currentTimeMillis();
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
        this.updatedAt = System.currentTimeMillis();
    }

    public Integer getDays() {
        return days;
    }

    public void setDays(Integer days) {
        this.days = days;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getTravelMode() {
        return travelMode;
    }

    public void setTravelMode(String travelMode) {
        this.travelMode = travelMode;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
        this.updatedAt = System.currentTimeMillis();
    }

    public Integer getBudget() {
        return budget;
    }

    public void setBudget(Integer budget) {
        this.budget = budget;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isDestinationConfirmed() {
        return destinationConfirmed;
    }

    public void setDestinationConfirmed(boolean destinationConfirmed) {
        this.destinationConfirmed = destinationConfirmed;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isDaysConfirmed() {
        return daysConfirmed;
    }

    public void setDaysConfirmed(boolean daysConfirmed) {
        this.daysConfirmed = daysConfirmed;
        this.updatedAt = System.currentTimeMillis();
    }

    public boolean isTravelModeConfirmed() {
        return travelModeConfirmed;
    }

    public void setTravelModeConfirmed(boolean travelModeConfirmed) {
        this.travelModeConfirmed = travelModeConfirmed;
        this.updatedAt = System.currentTimeMillis();
    }

    public String getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(String currentStage) {
        this.currentStage = currentStage;
        this.updatedAt = System.currentTimeMillis();
    }

    /**
     * 检查是否满足执行规划的最小要求
     */
    public boolean hasMinimumInfoForPlanning() {
        return destination != null && !destination.isEmpty() && destinationConfirmed;
    }

    /**
     * 获取缺失的字段列表
     */
    public java.util.List<String> getMissingFields() {
        java.util.List<String> missing = new java.util.ArrayList<>();
        if (destination == null || destination.isEmpty()) {
            missing.add("destination");
        } else if (!destinationConfirmed) {
            missing.add("destination_confirm");
        }
        return missing;
    }

    /**
     * 重置会话状态
     */
    public void reset() {
        this.destination = null;
        this.days = null;
        this.travelMode = null;
        this.startDate = null;
        this.budget = null;
        this.destinationConfirmed = false;
        this.daysConfirmed = false;
        this.travelModeConfirmed = false;
        this.currentStage = "COLLECT_INFO";
        this.status = "ACTIVE";
        this.updatedAt = System.currentTimeMillis();
    }
}
