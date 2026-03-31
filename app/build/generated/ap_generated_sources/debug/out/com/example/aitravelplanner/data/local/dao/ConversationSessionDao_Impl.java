package com.example.aitravelplanner.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.aitravelplanner.data.local.entity.ConversationSession;
import java.lang.Class;
import java.lang.Integer;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ConversationSessionDao_Impl implements ConversationSessionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ConversationSession> __insertionAdapterOfConversationSession;

  private final EntityDeletionOrUpdateAdapter<ConversationSession> __updateAdapterOfConversationSession;

  private final SharedSQLiteStatement __preparedStmtOfUpdateStatus;

  private final SharedSQLiteStatement __preparedStmtOfDeleteBySessionId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteOldCompletedSessions;

  public ConversationSessionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfConversationSession = new EntityInsertionAdapter<ConversationSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `conversation_sessions` (`id`,`sessionId`,`status`,`createdAt`,`updatedAt`,`destination`,`days`,`travelMode`,`startDate`,`budget`,`destinationConfirmed`,`daysConfirmed`,`travelModeConfirmed`,`currentStage`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ConversationSession entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getSessionId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSessionId());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getStatus());
        }
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getUpdatedAt());
        if (entity.getDestination() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDestination());
        }
        if (entity.getDays() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getDays());
        }
        if (entity.getTravelMode() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTravelMode());
        }
        if (entity.getStartDate() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getStartDate());
        }
        if (entity.getBudget() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getBudget());
        }
        final int _tmp = entity.isDestinationConfirmed() ? 1 : 0;
        statement.bindLong(11, _tmp);
        final int _tmp_1 = entity.isDaysConfirmed() ? 1 : 0;
        statement.bindLong(12, _tmp_1);
        final int _tmp_2 = entity.isTravelModeConfirmed() ? 1 : 0;
        statement.bindLong(13, _tmp_2);
        if (entity.getCurrentStage() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getCurrentStage());
        }
      }
    };
    this.__updateAdapterOfConversationSession = new EntityDeletionOrUpdateAdapter<ConversationSession>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `conversation_sessions` SET `id` = ?,`sessionId` = ?,`status` = ?,`createdAt` = ?,`updatedAt` = ?,`destination` = ?,`days` = ?,`travelMode` = ?,`startDate` = ?,`budget` = ?,`destinationConfirmed` = ?,`daysConfirmed` = ?,`travelModeConfirmed` = ?,`currentStage` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final ConversationSession entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getSessionId() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getSessionId());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getStatus());
        }
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getUpdatedAt());
        if (entity.getDestination() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getDestination());
        }
        if (entity.getDays() == null) {
          statement.bindNull(7);
        } else {
          statement.bindLong(7, entity.getDays());
        }
        if (entity.getTravelMode() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getTravelMode());
        }
        if (entity.getStartDate() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getStartDate());
        }
        if (entity.getBudget() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getBudget());
        }
        final int _tmp = entity.isDestinationConfirmed() ? 1 : 0;
        statement.bindLong(11, _tmp);
        final int _tmp_1 = entity.isDaysConfirmed() ? 1 : 0;
        statement.bindLong(12, _tmp_1);
        final int _tmp_2 = entity.isTravelModeConfirmed() ? 1 : 0;
        statement.bindLong(13, _tmp_2);
        if (entity.getCurrentStage() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getCurrentStage());
        }
        statement.bindLong(15, entity.getId());
      }
    };
    this.__preparedStmtOfUpdateStatus = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE conversation_sessions SET status = ? WHERE sessionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteBySessionId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM conversation_sessions WHERE sessionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteOldCompletedSessions = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM conversation_sessions WHERE status = 'COMPLETED' AND updatedAt < ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final ConversationSession session) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfConversationSession.insertAndReturnId(session);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final ConversationSession session) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfConversationSession.handle(session);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateStatus(final String sessionId, final String status) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStatus.acquire();
    int _argIndex = 1;
    if (status == null) {
      _stmt.bindNull(_argIndex);
    } else {
      _stmt.bindString(_argIndex, status);
    }
    _argIndex = 2;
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
      __preparedStmtOfUpdateStatus.release(_stmt);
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
  public void deleteOldCompletedSessions(final long timestamp) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteOldCompletedSessions.acquire();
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
      __preparedStmtOfDeleteOldCompletedSessions.release(_stmt);
    }
  }

  @Override
  public ConversationSession getBySessionId(final String sessionId) {
    final String _sql = "SELECT * FROM conversation_sessions WHERE sessionId = ?";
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
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final ConversationSession _result;
      if (_cursor.moveToFirst()) {
        _result = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _result.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _result.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _result.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _result.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _result.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _result.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _result.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _result.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _result.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _result.setCurrentStage(_tmpCurrentStage);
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
  public List<ConversationSession> getSessionsByStatus(final String status) {
    final String _sql = "SELECT * FROM conversation_sessions WHERE status = ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (status == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, status);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final List<ConversationSession> _result = new ArrayList<ConversationSession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationSession _item;
        _item = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _item.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _item.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _item.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _item.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _item.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _item.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _item.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _item.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _item.setCurrentStage(_tmpCurrentStage);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public ConversationSession getActiveSession() {
    final String _sql = "SELECT * FROM conversation_sessions WHERE status = 'ACTIVE' ORDER BY updatedAt DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final ConversationSession _result;
      if (_cursor.moveToFirst()) {
        _result = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _result.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _result.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _result.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _result.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _result.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _result.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _result.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _result.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _result.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _result.setCurrentStage(_tmpCurrentStage);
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
  public List<ConversationSession> getRecentSessions(final int limit) {
    final String _sql = "SELECT * FROM conversation_sessions ORDER BY updatedAt DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final List<ConversationSession> _result = new ArrayList<ConversationSession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationSession _item;
        _item = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _item.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _item.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _item.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _item.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _item.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _item.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _item.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _item.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _item.setCurrentStage(_tmpCurrentStage);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public int getActiveSessionCount() {
    final String _sql = "SELECT COUNT(*) FROM conversation_sessions WHERE status = 'ACTIVE'";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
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
  public List<ConversationSession> getSessionsAfter(final long timestamp) {
    final String _sql = "SELECT * FROM conversation_sessions WHERE updatedAt >= ? ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, timestamp);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final List<ConversationSession> _result = new ArrayList<ConversationSession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationSession _item;
        _item = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _item.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _item.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _item.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _item.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _item.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _item.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _item.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _item.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _item.setCurrentStage(_tmpCurrentStage);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<ConversationSession> getAllSessions() {
    final String _sql = "SELECT * FROM conversation_sessions ORDER BY updatedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfDestination = CursorUtil.getColumnIndexOrThrow(_cursor, "destination");
      final int _cursorIndexOfDays = CursorUtil.getColumnIndexOrThrow(_cursor, "days");
      final int _cursorIndexOfTravelMode = CursorUtil.getColumnIndexOrThrow(_cursor, "travelMode");
      final int _cursorIndexOfStartDate = CursorUtil.getColumnIndexOrThrow(_cursor, "startDate");
      final int _cursorIndexOfBudget = CursorUtil.getColumnIndexOrThrow(_cursor, "budget");
      final int _cursorIndexOfDestinationConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "destinationConfirmed");
      final int _cursorIndexOfDaysConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "daysConfirmed");
      final int _cursorIndexOfTravelModeConfirmed = CursorUtil.getColumnIndexOrThrow(_cursor, "travelModeConfirmed");
      final int _cursorIndexOfCurrentStage = CursorUtil.getColumnIndexOrThrow(_cursor, "currentStage");
      final List<ConversationSession> _result = new ArrayList<ConversationSession>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final ConversationSession _item;
        _item = new ConversationSession();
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
        final String _tmpStatus;
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _tmpStatus = null;
        } else {
          _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.setStatus(_tmpStatus);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item.setUpdatedAt(_tmpUpdatedAt);
        final String _tmpDestination;
        if (_cursor.isNull(_cursorIndexOfDestination)) {
          _tmpDestination = null;
        } else {
          _tmpDestination = _cursor.getString(_cursorIndexOfDestination);
        }
        _item.setDestination(_tmpDestination);
        final Integer _tmpDays;
        if (_cursor.isNull(_cursorIndexOfDays)) {
          _tmpDays = null;
        } else {
          _tmpDays = _cursor.getInt(_cursorIndexOfDays);
        }
        _item.setDays(_tmpDays);
        final String _tmpTravelMode;
        if (_cursor.isNull(_cursorIndexOfTravelMode)) {
          _tmpTravelMode = null;
        } else {
          _tmpTravelMode = _cursor.getString(_cursorIndexOfTravelMode);
        }
        _item.setTravelMode(_tmpTravelMode);
        final String _tmpStartDate;
        if (_cursor.isNull(_cursorIndexOfStartDate)) {
          _tmpStartDate = null;
        } else {
          _tmpStartDate = _cursor.getString(_cursorIndexOfStartDate);
        }
        _item.setStartDate(_tmpStartDate);
        final Integer _tmpBudget;
        if (_cursor.isNull(_cursorIndexOfBudget)) {
          _tmpBudget = null;
        } else {
          _tmpBudget = _cursor.getInt(_cursorIndexOfBudget);
        }
        _item.setBudget(_tmpBudget);
        final boolean _tmpDestinationConfirmed;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfDestinationConfirmed);
        _tmpDestinationConfirmed = _tmp != 0;
        _item.setDestinationConfirmed(_tmpDestinationConfirmed);
        final boolean _tmpDaysConfirmed;
        final int _tmp_1;
        _tmp_1 = _cursor.getInt(_cursorIndexOfDaysConfirmed);
        _tmpDaysConfirmed = _tmp_1 != 0;
        _item.setDaysConfirmed(_tmpDaysConfirmed);
        final boolean _tmpTravelModeConfirmed;
        final int _tmp_2;
        _tmp_2 = _cursor.getInt(_cursorIndexOfTravelModeConfirmed);
        _tmpTravelModeConfirmed = _tmp_2 != 0;
        _item.setTravelModeConfirmed(_tmpTravelModeConfirmed);
        final String _tmpCurrentStage;
        if (_cursor.isNull(_cursorIndexOfCurrentStage)) {
          _tmpCurrentStage = null;
        } else {
          _tmpCurrentStage = _cursor.getString(_cursorIndexOfCurrentStage);
        }
        _item.setCurrentStage(_tmpCurrentStage);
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
