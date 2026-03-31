package com.example.aitravelplanner.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.aitravelplanner.data.local.entity.ConversationSession;

import java.util.List;

/**
 * 会话数据访问对象
 */
@Dao
public interface ConversationSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ConversationSession session);

    @Update
    void update(ConversationSession session);

    @Query("SELECT * FROM conversation_sessions WHERE sessionId = :sessionId")
    ConversationSession getBySessionId(String sessionId);

    @Query("SELECT * FROM conversation_sessions WHERE status = :status ORDER BY updatedAt DESC")
    List<ConversationSession> getSessionsByStatus(String status);

    @Query("SELECT * FROM conversation_sessions WHERE status = 'ACTIVE' ORDER BY updatedAt DESC LIMIT 1")
    ConversationSession getActiveSession();

    @Query("SELECT * FROM conversation_sessions ORDER BY updatedAt DESC LIMIT :limit")
    List<ConversationSession> getRecentSessions(int limit);

    @Query("UPDATE conversation_sessions SET status = :status WHERE sessionId = :sessionId")
    void updateStatus(String sessionId, String status);

    @Query("DELETE FROM conversation_sessions WHERE sessionId = :sessionId")
    void deleteBySessionId(String sessionId);

    @Query("DELETE FROM conversation_sessions WHERE status = 'COMPLETED' AND updatedAt < :timestamp")
    void deleteOldCompletedSessions(long timestamp);

    @Query("SELECT COUNT(*) FROM conversation_sessions WHERE status = 'ACTIVE'")
    int getActiveSessionCount();

    @Query("SELECT * FROM conversation_sessions WHERE updatedAt >= :timestamp ORDER BY updatedAt DESC")
    List<ConversationSession> getSessionsAfter(long timestamp);

    @Query("SELECT * FROM conversation_sessions ORDER BY updatedAt DESC")
    List<ConversationSession> getAllSessions();
}
