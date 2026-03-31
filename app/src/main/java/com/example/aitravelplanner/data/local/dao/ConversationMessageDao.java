package com.example.aitravelplanner.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.aitravelplanner.data.local.entity.ConversationMessage;

import java.util.List;

/**
 * 对话消息数据访问对象
 */
@Dao
public interface ConversationMessageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(ConversationMessage message);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<ConversationMessage> messages);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    List<ConversationMessage> getMessagesBySessionId(String sessionId);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId ORDER BY timestamp DESC LIMIT :limit")
    List<ConversationMessage> getRecentMessages(String sessionId, int limit);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId AND role = :role ORDER BY timestamp DESC LIMIT 1")
    ConversationMessage getLastMessageByRole(String sessionId, String role);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId ORDER BY timestamp DESC LIMIT 1")
    ConversationMessage getLastMessage(String sessionId);

    @Query("DELETE FROM conversation_messages WHERE sessionId = :sessionId")
    void deleteBySessionId(String sessionId);

    @Query("DELETE FROM conversation_messages WHERE timestamp < :timestamp")
    void deleteOldMessages(long timestamp);

    @Query("SELECT COUNT(*) FROM conversation_messages WHERE sessionId = :sessionId")
    int getMessageCount(String sessionId);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId AND role = 'user' ORDER BY timestamp ASC")
    List<ConversationMessage> getUserMessages(String sessionId);

    @Query("SELECT * FROM conversation_messages WHERE sessionId = :sessionId AND extractedJson IS NOT NULL ORDER BY timestamp ASC")
    List<ConversationMessage> getMessagesWithExtraction(String sessionId);
}
