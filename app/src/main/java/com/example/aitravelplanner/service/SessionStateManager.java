package com.example.aitravelplanner.service;

import android.util.Log;

import com.example.aitravelplanner.data.local.entity.ConversationSession;
import com.example.aitravelplanner.data.repository.ConversationRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会话状态管理器
 * 类似 LangGraph 的状态管理功能
 */
public class SessionStateManager {

    private static final String TAG = "SessionStateManager";

    // 对话阶段
    public static final String STAGE_COLLECT_INFO = "COLLECT_INFO";
    public static final String STAGE_PLANNING = "PLANNING";
    public static final String STAGE_COMPLETED = "COMPLETED";

    // 意图类型
    public static final String INTENT_TRAVEL_PLAN = "TRAVEL_PLAN";
    public static final String INTENT_WEATHER_QUERY = "WEATHER_QUERY";
    public static final String INTENT_INFO_UPDATE = "INFO_UPDATE";
    public static final String INTENT_CONFIRMATION = "CONFIRMATION";
    public static final String INTENT_UNKNOWN = "UNKNOWN";

    // 追问模板
    private static final Map<String, String> QUESTION_TEMPLATES = new HashMap<>();
    static {
        QUESTION_TEMPLATES.put("destination", "请问您想去哪个城市旅游呢？");
        QUESTION_TEMPLATES.put("days", "请问您计划玩几天呢？");
        QUESTION_TEMPLATES.put("travelMode", "请问您偏好哪种出行方式？步行、公交还是自驾？");
        QUESTION_TEMPLATES.put("destination_confirm", "您是想去%s旅游吗？请确认一下。");
        QUESTION_TEMPLATES.put("more_info", "还需要了解其他信息吗？比如具体的出发日期或预算？");
    }

    private final ConversationRepository repository;

    public SessionStateManager(ConversationRepository repository) {
        this.repository = repository;
    }

    /**
     * 处理用户输入并更新状态
     * @param userInput 用户输入
     * @param extractedInfo 提取的结构化信息
     * @return 下一步行动
     */
    public ActionResult processInput(String userInput, ExtractedInfo extractedInfo) {
        ConversationSession session = repository.getCurrentSession();
        if (session == null) {
            session = repository.getOrCreateActiveSession();
        }

        // 保存用户消息
        repository.saveUserMessage(userInput, extractedInfo != null ? extractedInfo.toJson() : null);

        // 更新提取的信息到会话状态
        if (extractedInfo != null) {
            updateSessionFromExtraction(session, extractedInfo);
        }

        // 检测意图
        String intent = detectIntent(userInput, extractedInfo);

        // 根据当前阶段和意图决定下一步行动
        return determineNextAction(session, intent, extractedInfo);
    }

    /**
     * 从提取信息更新会话状态
     * 注意：当LLM返回的提取结果中某个字段为null时，表示用户没有提到该信息
     * 此时应该清除旧值，以便系统重新追问
     */
    private void updateSessionFromExtraction(ConversationSession session, ExtractedInfo info) {
        // 处理目的地
        if (info.destination != null && !info.destination.isEmpty()) {
            session.setDestination(info.destination);
            // 如果用户明确指定了目的地，认为已确认
            if (info.destinationConfidence > 0.8) {
                session.setDestinationConfirmed(true);
            }
        } else if (info.intent != null && "TRAVEL_PLAN".equals(info.intent)) {
            // 用户表达了旅游意图但没有提到目的地，清除旧的目的地
            // 这样系统会追问用户想去哪里
            session.setDestination(null);
            session.setDestinationConfirmed(false);
            Log.d(TAG, "用户未指定目的地，清除旧的目的地信息");
        }

        // 处理开始日期，并根据节假日自动推断天数
        if (info.startDate != null && !info.startDate.isEmpty()) {
            session.setStartDate(info.startDate);
            // 如果用户提到节假日但没说天数，根据节假日自动设置天数
            if (info.days == null || info.days <= 0) {
                int inferredDays = getDaysFromHoliday(info.startDate);
                if (inferredDays > 0) {
                    session.setDays(inferredDays);
                    session.setDaysConfirmed(true);
                    Log.d(TAG, "根据节假日 '" + info.startDate + "' 自动设置天数: " + inferredDays);
                }
            }
        }

        // 处理天数（用户明确指定的天数优先）
        if (info.days != null && info.days > 0) {
            session.setDays(info.days);
            session.setDaysConfirmed(true);
        }

        // 处理出行方式
        if (info.travelMode != null && !info.travelMode.isEmpty()) {
            session.setTravelMode(info.travelMode);
            session.setTravelModeConfirmed(true);
        }

        // 处理预算
        if (info.budget != null && info.budget > 0) {
            session.setBudget(info.budget);
        }

        repository.updateSession(session);
        Log.d(TAG, "会话状态已更新: " + sessionInfoToString(session));
    }

    /**
     * 节假日映射表：节假日名称 -> 默认天数
     */
    private static final java.util.Map<String, Integer> HOLIDAY_DAYS_MAP;
    static {
        HOLIDAY_DAYS_MAP = new java.util.HashMap<>();
        // 法定长假
        HOLIDAY_DAYS_MAP.put("国庆节", 7);
        HOLIDAY_DAYS_MAP.put("国庆", 7);
        HOLIDAY_DAYS_MAP.put("十一", 7);
        HOLIDAY_DAYS_MAP.put("春节", 7);
        HOLIDAY_DAYS_MAP.put("过年", 7);
        HOLIDAY_DAYS_MAP.put("新年", 7);
        // 三天小长假
        HOLIDAY_DAYS_MAP.put("清明节", 3);
        HOLIDAY_DAYS_MAP.put("清明", 3);
        HOLIDAY_DAYS_MAP.put("劳动节", 5);
        HOLIDAY_DAYS_MAP.put("五一", 5);
        HOLIDAY_DAYS_MAP.put("端午节", 3);
        HOLIDAY_DAYS_MAP.put("端午", 3);
        HOLIDAY_DAYS_MAP.put("中秋节", 3);
        HOLIDAY_DAYS_MAP.put("中秋", 3);
        HOLIDAY_DAYS_MAP.put("元旦", 3);
        HOLIDAY_DAYS_MAP.put("元旦节", 3);
        // 其他常见假期
        HOLIDAY_DAYS_MAP.put("五一劳动节", 5);
        HOLIDAY_DAYS_MAP.put("五一假期", 5);
        HOLIDAY_DAYS_MAP.put("十一假期", 7);
        HOLIDAY_DAYS_MAP.put("春节假期", 7);
    }

    /**
     * 根据节假日名称获取对应天数
     */
    private int getDaysFromHoliday(String holiday) {
        if (holiday == null || holiday.isEmpty()) {
            return -1;
        }
        Integer days = HOLIDAY_DAYS_MAP.get(holiday);
        if (days != null) {
            return days;
        }
        // 尝试模糊匹配
        for (java.util.Map.Entry<String, Integer> entry : HOLIDAY_DAYS_MAP.entrySet()) {
            if (holiday.contains(entry.getKey()) || entry.getKey().contains(holiday)) {
                return entry.getValue();
            }
        }
        return -1;
    }

    /**
     * 检测用户意图
     */
    private String detectIntent(String userInput, ExtractedInfo info) {
        if (info == null) {
            return INTENT_UNKNOWN;
        }

        // 如果用户确认了某个信息
        if (info.isConfirmation) {
            return INTENT_CONFIRMATION;
        }

        // 如果用户更新了信息
        if (info.destination != null || info.days != null || info.travelMode != null) {
            return INTENT_INFO_UPDATE;
        }

        // 如果是天气查询
        if (info.intent != null && "WEATHER_QUERY".equals(info.intent)) {
            return INTENT_WEATHER_QUERY;
        }

        // 如果包含旅游相关词汇
        if (userInput.contains("旅游") || userInput.contains("游玩") ||
            userInput.contains("行程") || userInput.contains("攻略")) {
            return INTENT_TRAVEL_PLAN;
        }

        return INTENT_TRAVEL_PLAN; // 默认为旅游规划
    }

    /**
     * 决定下一步行动
     */
    private ActionResult determineNextAction(ConversationSession session, String intent, ExtractedInfo info) {
        ActionResult result = new ActionResult();

        switch (intent) {
            case INTENT_WEATHER_QUERY:
                result.action = Action.EXECUTE_WEATHER_QUERY;
                result.city = info != null ? info.destination : session.getDestination();
                break;

            case INTENT_CONFIRMATION:
                // 处理确认逻辑
                if (session.getDestination() != null && !session.isDestinationConfirmed()) {
                    session.setDestinationConfirmed(true);
                    repository.updateSession(session);
                }
                // 检查是否可以开始规划
                if (session.hasMinimumInfoForPlanning()) {
                    result.action = Action.START_PLANNING;
                    session.setCurrentStage(STAGE_PLANNING);
                    repository.updateSession(session);
                } else {
                    result.action = Action.ASK_QUESTION;
                    result.question = getNextQuestion(session);
                }
                break;

            case INTENT_TRAVEL_PLAN:
            case INTENT_INFO_UPDATE:
            default:
                // 检查是否满足规划条件
                if (session.hasMinimumInfoForPlanning()) {
                    result.action = Action.START_PLANNING;
                    session.setCurrentStage(STAGE_PLANNING);
                    repository.updateSession(session);
                } else {
                    // 需要追问缺失信息
                    result.action = Action.ASK_QUESTION;
                    result.question = getNextQuestion(session);
                }
                break;
        }

        Log.d(TAG, "下一步行动: " + result.action + ", 当前阶段: " + session.getCurrentStage());
        return result;
    }

    /**
     * 获取下一个追问问题
     */
    private String getNextQuestion(ConversationSession session) {
        List<String> missingFields = session.getMissingFields();

        if (missingFields.isEmpty()) {
            // 信息已完整，询问是否需要补充更多信息
            return QUESTION_TEMPLATES.get("more_info");
        }

        String missingField = missingFields.get(0);

        // 特殊处理目的地确认
        if ("destination_confirm".equals(missingField)) {
            return String.format(QUESTION_TEMPLATES.get("destination_confirm"), session.getDestination());
        }

        String template = QUESTION_TEMPLATES.get(missingField);
        return template != null ? template : "请问您还需要什么信息？";
    }

    /**
     * 会话信息转字符串（用于日志）
     */
    private String sessionInfoToString(ConversationSession session) {
        return String.format("[destination=%s, days=%s, travelMode=%s, budget=%s, stage=%s]",
            session.getDestination(),
            session.getDays(),
            session.getTravelMode(),
            session.getBudget(),
            session.getCurrentStage()
        );
    }

    /**
     * 获取当前会话状态摘要
     */
    public String getSessionSummary() {
        ConversationSession session = repository.getCurrentSession();
        if (session == null) {
            return "当前没有活跃会话";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("目的地: ").append(session.getDestination() != null ? session.getDestination() : "未确定");
        sb.append(", 天数: ").append(session.getDays() != null ? session.getDays() + "天" : "未确定");
        sb.append(", 预算: ").append(session.getBudget() != null ? session.getBudget() + "元" : "未确定");
        sb.append(", 出行方式: ").append(session.getTravelMode() != null ? session.getTravelMode() : "未确定");
        sb.append(", 阶段: ").append(session.getCurrentStage());

        return sb.toString();
    }

    /**
     * 重置会话
     */
    public void resetSession() {
        repository.resetCurrentSession();
        Log.d(TAG, "会话已重置");
    }

    /**
     * 完成当前规划
     */
    public void completePlanning() {
        ConversationSession session = repository.getCurrentSession();
        if (session != null) {
            session.setCurrentStage(STAGE_COMPLETED);
            repository.updateSession(session);
        }
        repository.completeCurrentSession();
        Log.d(TAG, "规划已完成");
    }

    // ========== 内部类定义 ==========

    /**
     * 提取的结构化信息
     */
    public static class ExtractedInfo {
        public String intent;               // 意图
        public String destination;          // 目的地
        public double destinationConfidence; // 目的地置信度
        public Integer days;                // 天数
        public String travelMode;           // 出行方式
        public String startDate;            // 开始日期
        public Integer budget;              // 预算
        public boolean isConfirmation;      // 是否是确认
        public String confirmationField;    // 确认的字段

        public ExtractedInfo() {}

        /**
         * 转换为JSON字符串
         */
        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            if (destination != null) sb.append("\"destination\":\"").append(destination).append("\",");
            if (days != null) sb.append("\"days\":").append(days).append(",");
            if (travelMode != null) sb.append("\"travelMode\":\"").append(travelMode).append("\",");
            if (startDate != null) sb.append("\"startDate\":\"").append(startDate).append("\",");
            if (budget != null) sb.append("\"budget\":").append(budget).append(",");
            sb.append("\"isConfirmation\":").append(isConfirmation);
            sb.append("}");
            return sb.toString();
        }

        /**
         * 从JSON解析
         */
        public static ExtractedInfo fromJson(String json) {
            ExtractedInfo info = new ExtractedInfo();
            if (json == null || json.isEmpty()) return info;

            try {
                // 简单的JSON解析
                if (json.contains("\"destination\"")) {
                    int start = json.indexOf("\"destination\":\"") + 15;
                    int end = json.indexOf("\"", start);
                    if (start > 14 && end > start) {
                        info.destination = json.substring(start, end);
                    }
                }
                if (json.contains("\"days\":")) {
                    int start = json.indexOf("\"days\":") + 7;
                    int end = json.indexOf(",", start);
                    if (end == -1) end = json.indexOf("}", start);
                    if (start > 6 && end > start) {
                        info.days = Integer.parseInt(json.substring(start, end).trim());
                    }
                }
                if (json.contains("\"travelMode\"")) {
                    int start = json.indexOf("\"travelMode\":\"") + 14;
                    int end = json.indexOf("\"", start);
                    if (start > 13 && end > start) {
                        info.travelMode = json.substring(start, end);
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "JSON解析失败: " + e.getMessage());
            }

            return info;
        }
    }

    /**
     * 行动类型枚举
     */
    public enum Action {
        ASK_QUESTION,           // 追问缺失信息
        START_PLANNING,         // 开始规划
        EXECUTE_WEATHER_QUERY,  // 执行天气查询
        SHOW_RESULT,            // 显示结果
        WAIT_FOR_INPUT          // 等待用户输入
    }

    /**
     * 行动结果
     */
    public static class ActionResult {
        public Action action;
        public String question;     // 追问的问题
        public String city;         // 天气查询的城市
        public String message;      // 附加消息

        @Override
        public String toString() {
            return "ActionResult{action=" + action +
                   ", question='" + question + '\'' +
                   ", city='" + city + '\'' + '}';
        }
    }
}
