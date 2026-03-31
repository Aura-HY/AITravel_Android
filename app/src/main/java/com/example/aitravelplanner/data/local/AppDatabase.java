package com.example.aitravelplanner.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.aitravelplanner.data.local.dao.ConversationMessageDao;
import com.example.aitravelplanner.data.local.dao.ConversationSessionDao;
import com.example.aitravelplanner.data.local.entity.ConversationMessage;
import com.example.aitravelplanner.data.local.entity.ConversationSession;

/**
 * Room 数据库
 * 用于持久化会话和对话历史
 */
@Database(
    entities = {
        ConversationSession.class,
        ConversationMessage.class
    },
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;
    private static final String DATABASE_NAME = "ai_travel_planner_db";

    public abstract ConversationSessionDao conversationSessionDao();
    public abstract ConversationMessageDao conversationMessageDao();

    /**
     * 获取数据库实例（单例模式）
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                        context.getApplicationContext(),
                        AppDatabase.class,
                        DATABASE_NAME
                    )
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }

    /**
     * 在主线程执行数据库操作（仅用于测试）
     */
    public static AppDatabase getInstanceForTesting(Context context) {
        return Room.inMemoryDatabaseBuilder(
            context.getApplicationContext(),
            AppDatabase.class
        )
        .allowMainThreadQueries()
        .build();
    }
}
