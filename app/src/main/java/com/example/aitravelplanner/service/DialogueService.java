package com.example.aitravelplanner.service;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.aitravelplanner.api.LLMApiService;
import com.example.aitravelplanner.api.WeatherApiService;
import com.example.aitravelplanner.data.local.AppDatabase;
import com.example.aitravelplanner.data.local.entity.ConversationSession;
import com.example.aitravelplanner.data.repository.ConversationRepository;
import com.example.aitravelplanner.model.WeatherData;

/**
 * 对话服务
 * 集成多轮对话、状态管理、信息提取等功能
 * 类似 LangGraph 的 Graph 协调器
 */
public class DialogueService {

    private static final String TAG = "DialogueService";

    private final ConversationRepository repository;
    private final SessionStateManager stateManager;
    private final LLMApiService llmApiService;
    private final WeatherApiService weatherApiService;
    private final Handler mainHandler;  // 主线程Handler，用于确保回调在主线程执行

    // 回调接口
    public interface DialogueCallback {
        void onQuestion(String question);
        void onWeatherResult(String city, String result);
        void onTravelPlanStart(String destination);
        void onError(String error);
    }

    public DialogueService(Context context, LLMApiService llmApiService, WeatherApiService weatherApiService) {
        AppDatabase database = AppDatabase.getInstance(context);
        this.repository = new ConversationRepository(database);
        this.stateManager = new SessionStateManager(repository);
        this.llmApiService = llmApiService;
        this.weatherApiService = weatherApiService;
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    /**
     * 处理用户输入（主入口）
     * 这是类似 LangGraph 的入口节点
     */
    public void processUserInput(String userInput, DialogueCallback callback) {
        Log.d(TAG, "处理用户输入: " + userInput);

        // 确保有活跃会话
        ConversationSession session = repository.getOrCreateActiveSession();

        // 获取对话历史
        String history = repository.getFormattedHistory(5);
        Log.d(TAG, "对话历史: " + history);

        // 步骤1: 提取结构化信息
        SessionStateManager.ExtractedInfo extractedInfo = llmApiService.extractStructuredInfo(userInput, history);

        // 步骤2: 更新状态并决定下一步行动
        SessionStateManager.ActionResult action = stateManager.processInput(userInput, extractedInfo);

        // 步骤3: 根据行动执行对应逻辑
        executeAction(action, callback);
    }

    /**
     * 执行行动
     * 所有回调都通过主线程Handler执行，确保UI操作线程安全
     */
    private void executeAction(SessionStateManager.ActionResult action, DialogueCallback callback) {
        Log.d(TAG, "执行行动: " + action.action);

        switch (action.action) {
            case ASK_QUESTION:
                // 保存助手消息
                repository.saveAssistantMessage(action.question, "QUESTION");
                // 在主线程执行回调
                mainHandler.post(() -> callback.onQuestion(action.question));
                break;

            case EXECUTE_WEATHER_QUERY:
                executeWeatherQuery(action.city, callback);
                break;

            case START_PLANNING:
                ConversationSession session = repository.getCurrentSession();
                if (session != null) {
                    String destination = session.getDestination();
                    // 在主线程执行回调
                    mainHandler.post(() -> callback.onTravelPlanStart(destination));
                }
                break;

            case SHOW_RESULT:
                if (action.message != null) {
                    // 在主线程执行回调
                    mainHandler.post(() -> callback.onQuestion(action.message));
                }
                break;

            case WAIT_FOR_INPUT:
            default:
                // 等待用户输入，不做任何操作
                break;
        }
    }

    /**
     * 执行天气查询
     * 所有回调都通过主线程Handler执行，确保UI操作线程安全
     */
    private void executeWeatherQuery(String city, DialogueCallback callback) {
        new Thread(() -> {
            try {
                WeatherData weatherData = weatherApiService.getCurrentWeather(city);
                String response = llmApiService.generateWeatherResponse(city, weatherData);

                // 保存助手消息
                repository.saveAssistantMessage(response, "RESULT");

                // 在主线程执行回调
                mainHandler.post(() -> callback.onWeatherResult(city, response));

            } catch (Exception e) {
                Log.e(TAG, "天气查询失败: " + e.getMessage());
                // 在主线程执行错误回调
                mainHandler.post(() -> callback.onError("天气查询失败: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * 获取当前会话状态
     */
    public String getSessionStatus() {
        return stateManager.getSessionSummary();
    }

    /**
     * 获取当前会话
     */
    public ConversationSession getCurrentSession() {
        return repository.getCurrentSession();
    }

    /**
     * 重置会话
     */
    public void resetSession() {
        stateManager.resetSession();
        Log.d(TAG, "会话已重置");
    }

    /**
     * 完成规划
     */
    public void completePlanning() {
        stateManager.completePlanning();
    }

    /**
     * 保存助手回复
     */
    public void saveAssistantReply(String content, String messageType) {
        repository.saveAssistantMessage(content, messageType);
    }

    /**
     * 获取对话历史
     */
    public String getConversationHistory(int maxMessages) {
        return repository.getFormattedHistory(maxMessages);
    }

    /**
     * 获取检查点（用于状态持久化）
     */
    public ConversationRepository.SessionCheckpoint getCheckpoint() {
        return repository.getCheckpoint();
    }

    /**
     * 从检查点恢复
     */
    public void restoreFromCheckpoint(ConversationRepository.SessionCheckpoint checkpoint) {
        repository.restoreFromCheckpoint(checkpoint);
    }

    /**
     * 判断是否可以开始规划
     */
    public boolean canStartPlanning() {
        ConversationSession session = repository.getCurrentSession();
        return session != null && session.hasMinimumInfoForPlanning();
    }

    /**
     * 获取缺失的字段列表
     */
    public java.util.List<String> getMissingFields() {
        ConversationSession session = repository.getCurrentSession();
        return session != null ? session.getMissingFields() : new java.util.ArrayList<>();
    }
}
