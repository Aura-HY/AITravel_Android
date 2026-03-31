package com.example.aitravelplanner;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.aitravelplanner.adapter.HistoryRecordAdapter;
import com.example.aitravelplanner.data.local.AppDatabase;
import com.example.aitravelplanner.data.local.dao.ConversationMessageDao;
import com.example.aitravelplanner.data.local.dao.ConversationSessionDao;
import com.example.aitravelplanner.data.local.entity.ConversationMessage;
import com.example.aitravelplanner.data.local.entity.ConversationSession;
import com.example.aitravelplanner.model.ClockHistoryItem;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 历史记录页面
 * 展示用户的问答记录列表
 */
public class HistoryActivity extends AppCompatActivity {

    private static final String TAG = "HistoryActivity";

    private RecyclerView rvHistoryList;
    private HistoryRecordAdapter adapter;
    private LinearLayout llEmptyState;
    private TextView tvRecordCount;
    private ImageButton btnBack;
    private ImageButton btnClear;

    private AppDatabase database;
    private ExecutorService executor;
    private Handler mainHandler;

    private List<ClockHistoryItem> historyItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        initViews();
        initData();
        loadHistoryRecords();
    }

    private void initViews() {
        rvHistoryList = findViewById(R.id.rv_history_list);
        llEmptyState = findViewById(R.id.ll_empty_state);
        tvRecordCount = findViewById(R.id.tv_record_count);
        btnBack = findViewById(R.id.btn_back);
        btnClear = findViewById(R.id.btn_clear);

        // 设置RecyclerView
        adapter = new HistoryRecordAdapter(this);
        rvHistoryList.setLayoutManager(new LinearLayoutManager(this));
        rvHistoryList.setAdapter(adapter);

        // 列表点击事件
        adapter.setOnRecordClickListener((record, position) -> {
            openRecordDetail(record);
        });

        // 返回按钮
        btnBack.setOnClickListener(v -> finish());

        // 清空按钮
        btnClear.setOnClickListener(v -> showClearConfirmDialog());
    }

    private void initData() {
        database = AppDatabase.getInstance(this);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * 加载历史记录
     */
    private void loadHistoryRecords() {
        executor.execute(() -> {
            try {
                // 获取今天的开始时间戳
                Calendar calendar = Calendar.getInstance();
                calendar.set(Calendar.HOUR_OF_DAY, 0);
                calendar.set(Calendar.MINUTE, 0);
                calendar.set(Calendar.SECOND, 0);
                calendar.set(Calendar.MILLISECOND, 0);
                long todayStart = calendar.getTimeInMillis();

                // 查询今天的历史记录
                ConversationSessionDao sessionDao = database.conversationSessionDao();
                ConversationMessageDao messageDao = database.conversationMessageDao();

                List<ConversationSession> sessions = sessionDao.getSessionsAfter(todayStart);
                List<ClockHistoryItem> items = new ArrayList<>();

                for (ConversationSession session : sessions) {
                    // 获取该会话的用户消息
                    List<ConversationMessage> messages = messageDao.getMessagesBySessionId(session.getSessionId());
                    for (ConversationMessage msg : messages) {
                        if ("user".equals(msg.getRole())) {
                            ClockHistoryItem item = new ClockHistoryItem();
                            item.setId(msg.getId());
                            item.setSessionId(session.getSessionId());
                            item.setQuestion(msg.getContent());
                            item.setTimestamp(msg.getTimestamp());

                            // 判断类型
                            String content = msg.getContent().toLowerCase();
                            if (content.contains("天气") || content.contains("气温")) {
                                item.setType(ClockHistoryItem.Type.WEATHER_QUERY);
                            } else if (content.contains("旅游") || content.contains("行程") || content.contains("攻略")) {
                                item.setType(ClockHistoryItem.Type.TRAVEL_PLAN);
                            } else {
                                item.setType(ClockHistoryItem.Type.OTHER);
                            }

                            // 设置目的地
                            if (session.getDestination() != null) {
                                item.setDestination(session.getDestination());
                            }

                            // 获取助手回复作为answer
                            // 找到这条消息后面的助手回复
                            for (int i = messages.indexOf(msg) + 1; i < messages.size(); i++) {
                                ConversationMessage nextMsg = messages.get(i);
                                if ("assistant".equals(nextMsg.getRole())) {
                                    item.setAnswer(nextMsg.getContent());
                                    break;
                                }
                            }

                            // 设置摘要
                            item.setSummary(extractSummary(item.getQuestion()));

                            items.add(item);
                        }
                    }
                }

                // 更新UI
                mainHandler.post(() -> {
                    historyItems = items;
                    updateUI();
                });

            } catch (Exception e) {
                Log.e(TAG, "加载历史记录失败: " + e.getMessage());
                mainHandler.post(() -> {
                    Toast.makeText(this, "加载历史记录失败", Toast.LENGTH_SHORT).show();
                    updateUI();
                });
            }
        });
    }

    /**
     * 提取摘要
     */
    private String extractSummary(String content) {
        if (content == null || content.isEmpty()) return "";
        // 简单提取：取前5-10个字符
        int len = Math.min(content.length(), 10);
        return content.substring(0, len);
    }

    /**
     * 更新UI
     */
    private void updateUI() {
        // 更新列表
        adapter.setRecords(historyItems);

        // 更新记录数量
        tvRecordCount.setText("共" + historyItems.size() + "条记录");

        // 显示/隐藏空状态
        if (historyItems.isEmpty()) {
            llEmptyState.setVisibility(View.VISIBLE);
            rvHistoryList.setVisibility(View.GONE);
        } else {
            llEmptyState.setVisibility(View.GONE);
            rvHistoryList.setVisibility(View.VISIBLE);
        }
    }

    /**
     * 打开记录详情
     */
    private void openRecordDetail(ClockHistoryItem item) {
        // 跳转到详情页或恢复会话
        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("sessionId", item.getSessionId());
        intent.putExtra("question", item.getQuestion());
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

    /**
     * 显示清空确认对话框
     */
    private void showClearConfirmDialog() {
        new AlertDialog.Builder(this)
            .setTitle("清空历史记录")
            .setMessage("确定要清空所有历史记录吗？此操作不可恢复。")
            .setPositiveButton("清空", (dialog, which) -> clearHistory())
            .setNegativeButton("取消", null)
            .show();
    }

    /**
     * 清空历史记录
     */
    private void clearHistory() {
        executor.execute(() -> {
            try {
                database.clearAllTables();
                mainHandler.post(() -> {
                    historyItems.clear();
                    updateUI();
                    Toast.makeText(this, "历史记录已清空", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                Log.e(TAG, "清空历史记录失败: " + e.getMessage());
                mainHandler.post(() -> 
                    Toast.makeText(this, "清空失败", Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdown();
        }
    }
}
