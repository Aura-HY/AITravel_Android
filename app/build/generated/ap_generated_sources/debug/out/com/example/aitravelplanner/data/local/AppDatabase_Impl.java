package com.example.aitravelplanner.data.local;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.example.aitravelplanner.data.local.dao.ConversationMessageDao;
import com.example.aitravelplanner.data.local.dao.ConversationMessageDao_Impl;
import com.example.aitravelplanner.data.local.dao.ConversationSessionDao;
import com.example.aitravelplanner.data.local.dao.ConversationSessionDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile ConversationSessionDao _conversationSessionDao;

  private volatile ConversationMessageDao _conversationMessageDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `conversation_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` TEXT, `status` TEXT, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, `destination` TEXT, `days` INTEGER, `travelMode` TEXT, `startDate` TEXT, `budget` INTEGER, `destinationConfirmed` INTEGER NOT NULL, `daysConfirmed` INTEGER NOT NULL, `travelModeConfirmed` INTEGER NOT NULL, `currentStage` TEXT)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_conversation_sessions_sessionId` ON `conversation_sessions` (`sessionId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `conversation_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` TEXT, `role` TEXT, `content` TEXT, `timestamp` INTEGER NOT NULL, `extractedJson` TEXT, `messageType` TEXT, FOREIGN KEY(`sessionId`) REFERENCES `conversation_sessions`(`sessionId`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_conversation_messages_sessionId` ON `conversation_messages` (`sessionId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'f3179318c58f57165b8d28d1f530a43a')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `conversation_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `conversation_messages`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsConversationSessions = new HashMap<String, TableInfo.Column>(14);
        _columnsConversationSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("sessionId", new TableInfo.Column("sessionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("status", new TableInfo.Column("status", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("destination", new TableInfo.Column("destination", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("days", new TableInfo.Column("days", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("travelMode", new TableInfo.Column("travelMode", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("startDate", new TableInfo.Column("startDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("budget", new TableInfo.Column("budget", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("destinationConfirmed", new TableInfo.Column("destinationConfirmed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("daysConfirmed", new TableInfo.Column("daysConfirmed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("travelModeConfirmed", new TableInfo.Column("travelModeConfirmed", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationSessions.put("currentStage", new TableInfo.Column("currentStage", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysConversationSessions = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesConversationSessions = new HashSet<TableInfo.Index>(1);
        _indicesConversationSessions.add(new TableInfo.Index("index_conversation_sessions_sessionId", true, Arrays.asList("sessionId"), Arrays.asList("ASC")));
        final TableInfo _infoConversationSessions = new TableInfo("conversation_sessions", _columnsConversationSessions, _foreignKeysConversationSessions, _indicesConversationSessions);
        final TableInfo _existingConversationSessions = TableInfo.read(db, "conversation_sessions");
        if (!_infoConversationSessions.equals(_existingConversationSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "conversation_sessions(com.example.aitravelplanner.data.local.entity.ConversationSession).\n"
                  + " Expected:\n" + _infoConversationSessions + "\n"
                  + " Found:\n" + _existingConversationSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsConversationMessages = new HashMap<String, TableInfo.Column>(7);
        _columnsConversationMessages.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("sessionId", new TableInfo.Column("sessionId", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("role", new TableInfo.Column("role", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("content", new TableInfo.Column("content", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("extractedJson", new TableInfo.Column("extractedJson", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConversationMessages.put("messageType", new TableInfo.Column("messageType", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysConversationMessages = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysConversationMessages.add(new TableInfo.ForeignKey("conversation_sessions", "CASCADE", "NO ACTION", Arrays.asList("sessionId"), Arrays.asList("sessionId")));
        final HashSet<TableInfo.Index> _indicesConversationMessages = new HashSet<TableInfo.Index>(1);
        _indicesConversationMessages.add(new TableInfo.Index("index_conversation_messages_sessionId", false, Arrays.asList("sessionId"), Arrays.asList("ASC")));
        final TableInfo _infoConversationMessages = new TableInfo("conversation_messages", _columnsConversationMessages, _foreignKeysConversationMessages, _indicesConversationMessages);
        final TableInfo _existingConversationMessages = TableInfo.read(db, "conversation_messages");
        if (!_infoConversationMessages.equals(_existingConversationMessages)) {
          return new RoomOpenHelper.ValidationResult(false, "conversation_messages(com.example.aitravelplanner.data.local.entity.ConversationMessage).\n"
                  + " Expected:\n" + _infoConversationMessages + "\n"
                  + " Found:\n" + _existingConversationMessages);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "f3179318c58f57165b8d28d1f530a43a", "234ff8748fe86eab4bf16cd8eae21462");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "conversation_sessions","conversation_messages");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `conversation_sessions`");
      _db.execSQL("DELETE FROM `conversation_messages`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(ConversationSessionDao.class, ConversationSessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ConversationMessageDao.class, ConversationMessageDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public ConversationSessionDao conversationSessionDao() {
    if (_conversationSessionDao != null) {
      return _conversationSessionDao;
    } else {
      synchronized(this) {
        if(_conversationSessionDao == null) {
          _conversationSessionDao = new ConversationSessionDao_Impl(this);
        }
        return _conversationSessionDao;
      }
    }
  }

  @Override
  public ConversationMessageDao conversationMessageDao() {
    if (_conversationMessageDao != null) {
      return _conversationMessageDao;
    } else {
      synchronized(this) {
        if(_conversationMessageDao == null) {
          _conversationMessageDao = new ConversationMessageDao_Impl(this);
        }
        return _conversationMessageDao;
      }
    }
  }
}
