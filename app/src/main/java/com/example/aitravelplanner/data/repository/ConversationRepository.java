package com.example.aitravelplanner.data.repository;

import android.util.Log;

import com.example.aitravelplanner.data.local.AppDatabase;
import com.example.aitravelplanner.data.local.dao.ConversationMessageDao;
import com.example.aitravelplanner.data.local.dao.ConversationSessionDao;
import com.example.aitravelplanner.data.local.entity.ConversationMessage;
import com.example.aitravelplanner.data.local.entity.ConversationSession;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 会话仓库
 * 提供会话和消息的数据访问抽象层
 */
public class ConversationRepository {

    private static final String TAG = "ConversationRepository";

    private final ConversationSessionDao sessionDao;
    private final ConversationMessageDao messageDao;
    private final ExecutorService executor;

    // 当前活跃会话的内存缓存
    private ConversationSession currentSession;
    private final List<ConversationMessage> messageCache = new ArrayList<>();

    // 内存缓存（Checkpointer功能）
    private SessionCheckpoint checkpoint;

    public ConversationRepository(AppDatabase database) {
        this.sessionDao = database.conversationSessionDao();
        this.messageDao = database.conversationMessageDao();
        this.executor = Executors.newSingleThreadExecutor();
    }

    /**
     * 创建新会话
     */
    public ConversationSession createNewSession() {
        ConversationSession session = new ConversationSession();
        session.setSessionId(UUID.randomUUID().toString());
        session.setStatus("ACTIVE");
        session.setCurrentStage("COLLECT_INFO");

        executor.execute(() -> {
            long id = sessionDao.insert(session);
            session.setId(id);
            Log.d(TAG, "创建新会话: " + session.getSessionId());
        });

        currentSession = session;
        messageCache.clear();
        checkpoint = new SessionCheckpoint(session.getSessionId());

        return session;
    }

    /**
     * 获取或创建活跃会话
     */
    public ConversationSession getOrCreateActiveSession() {
        if (currentSession != null && "ACTIVE".equals(currentSession.getStatus())) {
            return currentSession;
        }

        // 尝试从数据库恢复
        executor.execute(() -> {
            ConversationSession session = sessionDao.getActiveSession();
            if (session != null) {
                currentSession = session;
                // 恢复消息缓存
                List<ConversationMessage> messages = messageDao.getMessagesBySessionId(session.getSessionId());
                synchronized (messageCache) {
                    messageCache.clear();
                    messageCache.addAll(messages);
                }
                Log.d(TAG, "恢复会话: " + session.getSessionId() + ", 消息数: " + messages.size());
            }
        });

        if (currentSession == null) {
            return createNewSession();
        }

        return currentSession;
    }

    /**
     * 获取当前会话
     */
    public ConversationSession getCurrentSession() {
        return currentSession;
    }

    /**
     * 保存用户消息
     */
    public void saveUserMessage(String content, String extractedJson) {
        if (currentSession == null) {
            Log.w(TAG, "没有活跃会话，无法保存消息");
            return;
        }

        ConversationMessage message = ConversationMessage.createUserMessage(
            currentSession.getSessionId(), content
        );
        message.setExtractedJson(extractedJson);

        synchronized (messageCache) {
            messageCache.add(message);
        }

        executor.execute(() -> messageDao.insert(message));
        Log.d(TAG, "保存用户消息: " + content);
    }

    /**
     * 保存助手消息
     */
    public void saveAssistantMessage(String content, String messageType) {
        if (currentSession == null) {
            Log.w(TAG, "没有活跃会话，无法保存消息");
            return;
        }

        ConversationMessage message = ConversationMessage.createAssistantMessage(
            currentSession.getSessionId(), content
        );
        message.setMessageType(messageType);

        synchronized (messageCache) {
            messageCache.add(message);
        }

        executor.execute(() -> messageDao.insert(message));
        Log.d(TAG, "保存助手消息: " + content);
    }

    /**
     * 更新会话状态
     */
    public void updateSession(ConversationSession session) {
        if (session == null) return;

        currentSession = session;
        executor.execute(() -> sessionDao.update(session));

        // 更新检查点
        if (checkpoint != null) {
            checkpoint.updateState(session);
        }
    }

    /**
     * 更新会话的提取信息
     */
    public void updateExtractedInfo(String destination, Integer days, String travelMode) {
        if (currentSession == null) return;

        if (destination != null && !destination.isEmpty()) {
            currentSession.setDestination(destination);
        }
        if (days != null && days > 0) {
            currentSession.setDays(days);
        }
        if (travelMode != null && !travelMode.isEmpty()) {
            currentSession.setTravelMode(travelMode);
        }

        updateSession(currentSession);
        Log.d(TAG, "更新提取信息: destination=" + destination + ", days=" + days + ", travelMode=" + travelMode);
    }

    /**
     * 确认字段
     */
    public void confirmField(String field) {
        if (currentSession == null) return;

        switch (field) {
            case "destination":
                currentSession.setDestinationConfirmed(true);
                break;
            case "days":
                currentSession.setDaysConfirmed(true);
                break;
            case "travelMode":
                currentSession.setTravelModeConfirmed(true);
                break;
        }

        updateSession(currentSession);
        Log.d(TAG, "确认字段: " + field);
    }

    /**
     * 获取对话历史（用于上下文）
     */
    public List<ConversationMessage> getMessageHistory() {
        synchronized (messageCache) {
            return new ArrayList<>(messageCache);
        }
    }

    /**
     * 获取格式化的对话历史（用于LLM上下文）
     */
    public String getFormattedHistory(int maxMessages) {
        StringBuilder sb = new StringBuilder();
        List<ConversationMessage> history;

        synchronized (messageCache) {
            if (messageCache.size() <= maxMessages) {
                history = new ArrayList<>(messageCache);
            } else {
                history = new ArrayList<>(messageCache.subList(
                    messageCache.size() - maxMessages, messageCache.size()
                ));
            }
        }

        for (ConversationMessage msg : history) {
            String role = "user".equals(msg.getRole()) ? "用户" : "助手";
            sb.append(role).append(": ").append(msg.getContent()).append("\n");
        }

        return sb.toString();
    }

    /**
     * 完成当前会话
     */
    public void completeCurrentSession() {
        if (currentSession == null) return;

        currentSession.setStatus("COMPLETED");
        currentSession.setCurrentStage("COMPLETED");
        executor.execute(() -> sessionDao.update(currentSession));

        Log.d(TAG, "完成会话: " + currentSession.getSessionId());
    }

    /**
     * 重置当前会话
     */
    public void resetCurrentSession() {
        if (currentSession == null) {
            createNewSession();
            return;
        }

        currentSession.reset();
        executor.execute(() -> sessionDao.update(currentSession));

        synchronized (messageCache) {
            messageCache.clear();
        }

        checkpoint = new SessionCheckpoint(currentSession.getSessionId());
        Log.d(TAG, "重置会话: " + currentSession.getSessionId());
    }

    /**
     * 获取检查点（用于状态序列化）
     */
    public SessionCheckpoint getCheckpoint() {
        return checkpoint;
    }

    /**
     * 从检查点恢复状态
     */
    public void restoreFromCheckpoint(SessionCheckpoint checkpoint) {
        this.checkpoint = checkpoint;
        this.currentSession = checkpoint.getState();
        Log.d(TAG, "从检查点恢复: " + checkpoint.getSessionId());
    }

    /**
     * 清理旧数据
     */
    public void cleanupOldData(long beforeTimestamp) {
        executor.execute(() -> {
            sessionDao.deleteOldCompletedSessions(beforeTimestamp);
            messageDao.deleteOldMessages(beforeTimestamp);
            Log.d(TAG, "清理旧数据完成");
        });
    }

    /**
     * 会话检查点类（模拟 LangGraph Checkpointer）
     */
    public static class SessionCheckpoint {
        private final String sessionId;
        private ConversationSession state;
        private long checkpointTime;

        public SessionCheckpoint(String sessionId) {
            this.sessionId = sessionId;
            this.checkpointTime = System.currentTimeMillis();
        }

        public void updateState(ConversationSession state) {
            this.state = state;
            this.checkpointTime = System.currentTimeMillis();
        }

        public ConversationSession getState() {
            return state;
        }

        public String getSessionId() {
            return sessionId;
        }

        public long getCheckpointTime() {
            return checkpointTime;
        }

        /**
         * 序列化检查点（用于持久化）
         */
        public String serialize() {
            // 简单的序列化实现
            return sessionId + "|" + checkpointTime + "|" +
                   (state != null ? state.getDestination() : "") + "|" +
                   (state != null && state.getDays() != null ? state.getDays() : 0);
        }

        /**
         * 从序列化字符串恢复
         */
        public static SessionCheckpoint deserialize(String data) {
            String[] parts = data.split("\\|");
            if (parts.length >= 2) {
                SessionCheckpoint cp = new SessionCheckpoint(parts[0]);
                cp.checkpointTime = Long.parseLong(parts[1]);
                return cp;
            }
            return null;
        }
    }
}
