package com.example.aitravelplanner.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.aitravelplanner.data.local.entity.ConversationMessage;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ConversationMessageDao_Impl implements ConversationMessageDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ConversationMessage> __insertionAdapterOfConversationMessage;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBySessionId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOldMessages;

  public ConversationMessageDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfConversationMessage = new EntityInsertionAdapter<ConversationMessage>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `conversation_messages` (`id`,`sessionId`,`role`,`content`,`timestamp`,`extractedJson`,`messageType`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ConversationMessage entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getSessionId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSessionId());
        }
        if (entity.getRole() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getRole());
        }
        if (entity.getContent() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getContent());
        }
        statement.bindLong(5, entity.getTimestamp());
        if (entity.getExtractedJson() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getExtractedJson());
        }
        if (entity.getMessageType() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getMessageType());
        }
      }
    };
    this.__preparedStmtOfDeleteBySessionId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM conversation_messages WHERE sessionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOldMessages = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM conversation_messages WHERE timestamp < ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final ConversationMessage message) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfConversationMessage.insertAndReturnId(message);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<ConversationMessage> messages) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfConversationMessage.insert(messages);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteBySessionId(final String sessionId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteBySessionId.acquire();
    int _argIndex = 1;
    if (sessionId == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, sessionId);
    }
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteBySessionId.release(_stmt);
    }
  }

  @Override
  public void deleteOldMessages(final long timestamp) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOldMessages.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, timestamp);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteOldMessages.release(_stmt);
    }
  }

  @Override
  public List<ConversationMessage> getMessagesBySessionId(final String sessionId) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final List<ConversationMessage> _result = new ArrayList<ConversationMessage>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationMessage _item;
        _item = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _item.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _item.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _item.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _item.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _item.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _item.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _item.setMessageType(_tmpMessageType);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ConversationMessage> getRecentMessages(final String sessionId, final int limit) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? ORDER BY timestamp DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final List<ConversationMessage> _result = new ArrayList<ConversationMessage>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationMessage _item;
        _item = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _item.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _item.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _item.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _item.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _item.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _item.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _item.setMessageType(_tmpMessageType);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ConversationMessage getLastMessageByRole(final String sessionId, final String role) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? AND role = ? ORDER BY timestamp DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    _argIndex = 2;
    if (role == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, role);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final ConversationMessage _result;
      if (_cursor.moveToFirst()) {
        _result = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _result.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _result.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _result.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _result.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _result.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _result.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _result.setMessageType(_tmpMessageType);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ConversationMessage getLastMessage(final String sessionId) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? ORDER BY timestamp DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final ConversationMessage _result;
      if (_cursor.moveToFirst()) {
        _result = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _result.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _result.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _result.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _result.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _result.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _result.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _result.setMessageType(_tmpMessageType);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getMessageCount(final String sessionId) {
    final String _sql = "SELECT COUNT(*) FROM conversation_messages WHERE sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ConversationMessage> getUserMessages(final String sessionId) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? AND role = 'user' ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final List<ConversationMessage> _result = new ArrayList<ConversationMessage>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationMessage _item;
        _item = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _item.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _item.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _item.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _item.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _item.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _item.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _item.setMessageType(_tmpMessageType);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ConversationMessage> getMessagesWithExtraction(final String sessionId) {
    final String _sql = "SELECT * FROM conversation_messages WHERE sessionId = ? AND extractedJson IS NOT NULL ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (sessionId == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, sessionId);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfRole = CursorUtil.getColumnIndexOrThrow(_cursor, "role");
      final int _cursorIndexOfContent = CursorUtil.getColumnIndexOrThrow(_cursor, "content");
      final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
      final int _cursorIndexOfExtractedJson = CursorUtil.getColumnIndexOrThrow(_cursor, "extractedJson");
      final int _cursorIndexOfMessageType = CursorUtil.getColumnIndexOrThrow(_cursor, "messageType");
      final List<ConversationMessage> _result = new ArrayList<ConversationMessage>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationMessage _item;
        _item = new ConversationMessage();
        final long _tmpId;
        _tmpId = _cursor.getLong(_cursorIndexOfId);
        _item.setId(_tmpId);
        final String _tmpSessionId;
        if (_cursor.isNull(_cursorIndexOfSessionId)) {
          _tmpSessionId = null;
        } else {
          _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
        }
        _item.setSessionId(_tmpSessionId);
        final String _tmpRole;
        if (_cursor.isNull(_cursorIndexOfRole)) {
          _tmpRole = null;
        } else {
          _tmpRole = _cursor.getString(_cursorIndexOfRole);
        }
        _item.setRole(_tmpRole);
        final String _tmpContent;
        if (_cursor.isNull(_cursorIndexOfContent)) {
          _tmpContent = null;
        } else {
          _tmpContent = _cursor.getString(_cursorIndexOfContent);
        }
        _item.setContent(_tmpContent);
        final long _tmpTimestamp;
        _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
        _item.setTimestamp(_tmpTimestamp);
        final String _tmpExtractedJson;
        if (_cursor.isNull(_cursorIndexOfExtractedJson)) {
          _tmpExtractedJson = null;
        } else {
          _tmpExtractedJson = _cursor.getString(_cursorIndexOfExtractedJson);
        }
        _item.setExtractedJson(_tmpExtractedJson);
        final String _tmpMessageType;
        if (_cursor.isNull(_cursorIndexOfMessageType)) {
          _tmpMessageType = null;
        } else {
          _tmpMessageType = _cursor.getString(_cursorIndexOfMessageType);
        }
        _item.setMessageType(_tmpMessageType);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
