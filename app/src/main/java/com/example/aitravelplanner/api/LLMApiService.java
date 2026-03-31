package com.example.aitravelplanner.api;

import android.util.Log;

import com.example.aitravelplanner.config.ApiConfig;
import com.example.aitravelplanner.model.TravelMode;
import com.example.aitravelplanner.model.TravelPlan;
import com.example.aitravelplanner.model.WeatherData;
import com.example.aitravelplanner.service.SessionStateManager;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LLMApiService {

    private static final String TAG = "LLMApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private OkHttpClient client;
    private Gson gson;
    private AMapApiService aMapApiService;

    /**
     * 用户意图枚举
     */
    public enum UserIntent {
        WEATHER_QUERY,      // 天气查询
        TRAVEL_PLAN,        // 旅游规划
        UNKNOWN             // 未知意图
    }

    public LLMApiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    /**
     * 设置高德地图 API 服务（用于地理编码）
     */
    public void setAMapApiService(AMapApiService aMapApiService) {
        this.aMapApiService = aMapApiService;
    }

    /**
     * 检测用户意图
     * @param userInput 用户原始输入
     * @return 意图类型
     */
    public UserIntent detectIntent(String userInput) {
        if (userInput == null || userInput.isEmpty()) {
            return UserIntent.UNKNOWN;
        }

        // 首先尝试关键词匹配（快速识别）
        if (isWeatherQuery(userInput)) {
            Log.d(TAG, "检测到天气查询意图（关键词匹配）");
            return UserIntent.WEATHER_QUERY;
        }

        // 使用LLM进行意图识别（更精确但较慢）
        try {
            String prompt = String.format(
                "请分析以下用户输入的意图，只返回一个意图标签：\n" +
                "WEATHER_QUERY - 天气查询（如询问天气、气温、下雨等）\n" +
                "TRAVEL_PLAN - 旅游规划（如想去某地旅游、行程规划等）\n" +
                "UNKNOWN - 其他意图\n\n" +
                "用户输入：「%s」\n\n" +
                "只返回一个意图标签，不要其他内容。",
                userInput
            );

            String response = callLLMApi(prompt).trim().toUpperCase();
            Log.d(TAG, "LLM意图识别结果: " + response);

            if (response.contains("WEATHER")) {
                return UserIntent.WEATHER_QUERY;
            } else if (response.contains("TRAVEL")) {
                return UserIntent.TRAVEL_PLAN;
            }
        } catch (IOException e) {
            Log.e(TAG, "LLM意图识别失败: " + e.getMessage());
        }

        return UserIntent.UNKNOWN;
    }

    /**
     * 判断是否为天气查询（关键词匹配）
     * @param userInput 用户输入
     * @return 是否为天气查询
     */
    private boolean isWeatherQuery(String userInput) {
        String[] weatherKeywords = {
            "天气", "气温", "温度", "下雨", "下雨吗", "有雨", "会下雨",
            "晴天", "阴天", "多云", "刮风", "风大", "冷吗", "热吗",
            "当地天气", "现在天气", "今天天气", "天气怎么样", "天气如何",
            "穿什么", "带伞", "紫外线", "湿度", "空气", "雾霾"
        };

        String lowerInput = userInput.toLowerCase();
        for (String keyword : weatherKeywords) {
            if (lowerInput.contains(keyword)) {
                // 排除同时包含旅游规划关键词的情况
                if (userInput.contains("旅游") || userInput.contains("游玩") ||
                    userInput.contains("行程") || userInput.contains("攻略")) {
                    return false;
                }
                return true;
            }
        }
        return false;
    }

    /**
     * 生成天气查询回复
     * @param city 城市名称
     * @param weatherData 实时天气数据
     * @return 自然语言回复
     */
    public String generateWeatherResponse(String city, WeatherData weatherData) {
        if (weatherData == null || weatherData.getCurrentWeather() == null) {
            return "抱歉，暂时无法获取" + (city != null ? city : "您所在地区") + "的天气信息，请稍后再试。";
        }

        WeatherData.CurrentWeather current = weatherData.getCurrentWeather();

        // 构建基础天气描述
        StringBuilder response = new StringBuilder();
        response.append(city != null ? city : "您所在地区");
        response.append(current.toDescription());

        // 添加穿衣建议
        String clothingAdvice = getClothingAdvice(current);
        if (clothingAdvice != null) {
            response.append("\n\n").append(clothingAdvice);
        }

        // 添加出行建议
        String travelAdvice = getTravelAdvice(current);
        if (travelAdvice != null) {
            response.append("\n").append(travelAdvice);
        }

        return response.toString();
    }

    /**
     * 根据天气获取穿衣建议
     */
    private String getClothingAdvice(WeatherData.CurrentWeather weather) {
        int temp = weather.getTemperature();
        String condition = weather.getCondition();

        StringBuilder advice = new StringBuilder("穿衣建议：");

        if (temp <= 0) {
            advice.append("气温极低，建议穿羽绒服、棉衣，戴帽子手套，注意保暖防冻。");
        } else if (temp <= 10) {
            advice.append("气温较低，建议穿厚外套、毛衣，注意保暖。");
        } else if (temp <= 20) {
            advice.append("气温适中，建议穿薄外套或夹克，早晚温差大注意增减衣物。");
        } else if (temp <= 28) {
            advice.append("气温舒适，适合穿T恤、衬衫等轻薄衣物。");
        } else {
            advice.append("气温较高，建议穿轻薄透气的衣物，注意防晒和补充水分。");
        }

        // 根据天气状况补充建议
        if (condition != null) {
            if (condition.contains("雨")) {
                advice.append(" 有雨，记得带伞出门。");
            } else if (condition.contains("雪")) {
                advice.append(" 有雪，注意路滑，穿防滑鞋。");
            } else if (condition.contains("晴") && temp > 25) {
                advice.append(" 阳光强烈，建议戴墨镜、涂防晒霜。");
            }
        }

        return advice.toString();
    }

    /**
     * 根据天气获取出行建议
     */
    private String getTravelAdvice(WeatherData.CurrentWeather weather) {
        String condition = weather.getCondition();
        int windSpeed = weather.getWindSpeed();
        int visibility = weather.getVisibility();

        StringBuilder advice = new StringBuilder("出行提示：");

        boolean hasWarning = false;

        if (condition != null && condition.contains("雨")) {
            advice.append("有降雨，路面湿滑，驾车减速慢行。");
            hasWarning = true;
        }

        if (condition != null && condition.contains("雪")) {
            advice.append("有降雪，出行注意安全，尽量减少外出。");
            hasWarning = true;
        }

        if (windSpeed > 30) {
            advice.append("风力较大，户外活动注意安全。");
            hasWarning = true;
        }

        if (visibility > 0 && visibility < 5) {
            advice.append("能见度较低，驾车请开启雾灯，保持安全距离。");
            hasWarning = true;
        }

        if (!hasWarning) {
            if (condition != null && condition.contains("晴")) {
                advice.append("天气晴好，适合户外活动和出游。");
            } else if (condition != null && condition.contains("云")) {
                advice.append("天气多云，适合出行，注意防晒。");
            } else {
                advice.append("天气状况良好，适合正常出行。");
            }
        }

        return advice.toString();
    }

    /**
     * 从用户输入提取结构化信息（JSON格式）
     * 这是核心的信息提取方法，用于多轮对话
     * @param userInput 用户输入
     * @param conversationHistory 对话历史（可为空）
     * @return 提取的结构化信息
     */
    public SessionStateManager.ExtractedInfo extractStructuredInfo(String userInput, String conversationHistory) {
        SessionStateManager.ExtractedInfo info = new SessionStateManager.ExtractedInfo();

        // 构建提取提示词
        String prompt = buildExtractionPrompt(userInput, conversationHistory);

        try {
            String response = callLLMApi(prompt);
            Log.d(TAG, "LLM提取响应: " + response);

            // 解析JSON响应
            parseExtractionResponse(response, info, userInput);

            // 如果LLM没有提取到destination，尝试后备提取
            if (info.destination == null || info.destination.isEmpty()) {
                Log.d(TAG, "LLM未提取到destination，尝试后备提取");
                String fallbackDestination = extractCityFromInput(userInput);
                if (fallbackDestination != null && isValidDestination(fallbackDestination, userInput)) {
                    info.destination = fallbackDestination;
                    info.destinationConfidence = 0.6;
                    // 如果intent为空，设置为TRAVEL_PLAN
                    if (info.intent == null || info.intent.isEmpty()) {
                        info.intent = "TRAVEL_PLAN";
                    }
                    Log.d(TAG, "后备提取destination成功: " + fallbackDestination);
                }
            }

            // 如果LLM没有提取到budget或budget为无效值，尝试后备提取
            if (info.budget == null || info.budget <= 0) {
                int fallbackBudget = extractBudget(userInput);
                if (fallbackBudget > 0) {
                    info.budget = fallbackBudget;
                    Log.d(TAG, "后备提取budget成功: " + fallbackBudget);
                } else {
                    Log.d(TAG, "后备提取budget失败，未找到预算信息");
                }
            }

        } catch (IOException e) {
            Log.e(TAG, "结构化信息提取失败: " + e.getMessage());
            // 尝试使用规则提取作为后备
            fallbackExtraction(userInput, info);
        }

        return info;
    }

    /**
     * 构建结构化提取提示词
     * 明确说明如何处理节假日、时间等非地点信息
     */
    private String buildExtractionPrompt(String userInput, String conversationHistory) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("请从用户的输入中提取结构化信息，以JSON格式返回。\n\n");

        // 添加对话历史作为上下文
        if (conversationHistory != null && !conversationHistory.isEmpty()) {
            prompt.append("【对话历史】\n").append(conversationHistory).append("\n\n");
        }

        prompt.append("【当前用户输入】\n").append(userInput).append("\n\n");

        prompt.append("【输出格式要求】\n");
        prompt.append("请返回以下JSON格式（只返回JSON，不要其他内容）：\n");
        prompt.append("{\n");
        prompt.append("  \"intent\": \"TRAVEL_PLAN 或 WEATHER_QUERY 或 INFO_UPDATE 或 CONFIRMATION\",\n");
        prompt.append("  \"destination\": \"目的地城市（必须是具体的城市名称，如'北京'、'上海'、'九寨沟'等）\",\n");
        prompt.append("  \"days\": 天数（数字，如果用户提到了）,\n");
        prompt.append("  \"travelMode\": \"walking 或 transit 或 driving（如果用户提到了出行方式）\",\n");
        prompt.append("  \"startDate\": \"出发日期或时间（如'国庆'、'五一'、'下周'等）\",\n");
        prompt.append("  \"budget\": 预算金额（数字，如果用户提到了）,\n");
        prompt.append("  \"isConfirmation\": true或false（用户是否在确认信息）,\n");
        prompt.append("  \"confirmationField\": \"确认的字段名称（如果是确认操作）\"\n");
        prompt.append("}\n\n");

        prompt.append("【重要规则】\n");
        prompt.append("1. destination 必须是明确的城市或景点名称，不能是时间词或代词\n");
        prompt.append("2. 如果用户只提到时间（如'国庆'、'五一'、'下周'）但没有提到地点，destination 应为 null\n");
        prompt.append("3. '国庆'、'五一'、'春节'、'清明'、'端午'、'中秋'、'元旦'等是节假日，属于 startDate 而非 destination\n");
        prompt.append("4. '我国庆'、'我国'、'我们'、'我想'等不是地点，destination 不应包含这些词\n");
        prompt.append("5. 如果无法确定具体目的地，destination 设为 null\n\n");

        prompt.append("【示例】\n");
        prompt.append("用户输入: \"我想去九寨沟玩三天\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":\"九寨沟\",\"days\":3,\"isConfirmation\":false}\n\n");

        prompt.append("用户输入: \"我国庆想去旅游\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":null,\"startDate\":\"国庆\",\"isConfirmation\":false}\n\n");

        prompt.append("用户输入: \"五一去北京玩\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":\"北京\",\"startDate\":\"五一\",\"isConfirmation\":false}\n\n");

        prompt.append("用户输入: \"劳动节想去哈尔滨玩，预算4000\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":\"哈尔滨\",\"startDate\":\"劳动节\",\"budget\":4000,\"isConfirmation\":false}\n\n");

        prompt.append("用户输入: \"是的，就这个城市\"\n");
        prompt.append("输出: {\"intent\":\"CONFIRMATION\",\"isConfirmation\":true,\"confirmationField\":\"destination\"}\n\n");

        prompt.append("用户输入: \"当地天气怎么样\"\n");
        prompt.append("输出: {\"intent\":\"WEATHER_QUERY\",\"isConfirmation\":false}\n\n");

        prompt.append("【重要：短输入处理】\n");
        prompt.append("当用户输入仅为城市名（如\"茂名\"、\"东莞\"、\"北京\"等），这是对目的地追问的回答：\n");
        prompt.append("用户输入: \"茂名\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":\"茂名\",\"isConfirmation\":false}\n\n");
        prompt.append("用户输入: \"东莞\"\n");
        prompt.append("输出: {\"intent\":\"TRAVEL_PLAN\",\"destination\":\"东莞\",\"isConfirmation\":false}\n\n");

        prompt.append("现在请分析用户的输入并返回JSON：");

        return prompt.toString();
    }

    /**
     * 解析提取响应
     * 包含对destination的后处理验证
     */
    private void parseExtractionResponse(String response, SessionStateManager.ExtractedInfo info, String userInput) {
        // 提取JSON部分
        String jsonStr = extractJsonFromResponse(response);
        if (jsonStr == null || jsonStr.isEmpty()) {
            Log.w(TAG, "无法从响应中提取JSON");
            return;
        }

        try {
            JsonObject json = JsonParser.parseString(jsonStr).getAsJsonObject();

            if (json.has("intent") && !json.get("intent").isJsonNull()) {
                info.intent = json.get("intent").getAsString();
            }

            if (json.has("destination") && !json.get("destination").isJsonNull()) {
                String destination = json.get("destination").getAsString();
                // 验证destination是否有效
                if (isValidDestination(destination, userInput)) {
                    info.destination = destination;
                    info.destinationConfidence = 0.9; // LLM提取，置信度较高
                } else {
                    Log.w(TAG, "LLM提取的destination无效，已忽略: " + destination);
                    info.destination = null;
                }
            }

            if (json.has("days") && !json.get("days").isJsonNull()) {
                info.days = json.get("days").getAsInt();
            }

            if (json.has("travelMode") && !json.get("travelMode").isJsonNull()) {
                info.travelMode = json.get("travelMode").getAsString();
            }

            if (json.has("startDate") && !json.get("startDate").isJsonNull()) {
                info.startDate = json.get("startDate").getAsString();
                Log.d(TAG, "LLM提取startDate成功: " + info.startDate);
            }

            if (json.has("budget") && !json.get("budget").isJsonNull()) {
                try {
                    info.budget = json.get("budget").getAsInt();
                    Log.d(TAG, "LLM提取预算成功: " + info.budget + "元");
                } catch (Exception e) {
                    Log.w(TAG, "LLM预算字段解析失败: " + e.getMessage());
                }
            }

            if (json.has("isConfirmation") && !json.get("isConfirmation").isJsonNull()) {
                info.isConfirmation = json.get("isConfirmation").getAsBoolean();
            }

            if (json.has("confirmationField") && !json.get("confirmationField").isJsonNull()) {
                info.confirmationField = json.get("confirmationField").getAsString();
            }

            Log.d(TAG, "解析提取结果: " + info.toJson());

        } catch (Exception e) {
            Log.e(TAG, "JSON解析失败: " + e.getMessage());
        }
    }

    /**
     * 从响应中提取JSON字符串
     */
    private String extractJsonFromResponse(String response) {
        if (response == null || response.isEmpty()) {
            return null;
        }

        // 尝试匹配 { } 包裹的JSON
        Pattern pattern = Pattern.compile("\\{[^{}]*\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(response);

        if (matcher.find()) {
            return matcher.group();
        }

        // 尝试匹配更复杂的嵌套JSON
        int start = response.indexOf('{');
        int end = response.lastIndexOf('}');
        if (start != -1 && end != -1 && end > start) {
            return response.substring(start, end + 1);
        }

        return null;
    }

    /**
     * 后备提取方法（规则匹配）
     * 只有明确匹配到城市名称时才设置destination
     */
    private void fallbackExtraction(String userInput, SessionStateManager.ExtractedInfo info) {
        info.intent = "TRAVEL_PLAN";

        // 尝试提取目的地（必须明确匹配城市名称）
        String destination = extractCityFromInput(userInput);
        if (destination != null && isValidDestination(destination, userInput)) {
            info.destination = destination;
            info.destinationConfidence = 0.6;
        }

        // 尝试提取天数（优先从节假日推断，再从数字提取）
        int days = extractDaysFromNumeric(userInput);
        if (days > 0) {
            info.days = days;
            Log.d(TAG, "后备提取天数(数字): " + days);
        } else {
            days = extractDaysFromHoliday(userInput);
            if (days > 0) {
                info.days = days;
                Log.d(TAG, "后备提取天数(节假日): " + days);
            }
        }

        // 尝试识别节假日作为startDate
        String startDate = extractStartDate(userInput);
        if (startDate != null) {
            info.startDate = startDate;
        }

        // 尝试提取出行方式
        if (userInput.contains("步行") || userInput.contains("走路")) {
            info.travelMode = "walking";
        } else if (userInput.contains("公交") || userInput.contains("地铁") || userInput.contains("公共交通")) {
            info.travelMode = "transit";
        } else if (userInput.contains("开车") || userInput.contains("自驾") || userInput.contains("驾车")) {
            info.travelMode = "driving";
        }

        // 尝试提取预算
        int budget = extractBudget(userInput);
        if (budget > 0) {
            info.budget = budget;
            Log.d(TAG, "后备提取预算: " + budget + "元");
        } else {
            Log.d(TAG, "后备提取预算失败，未找到预算信息");
        }

        // 检测确认
        if (userInput.contains("是的") || userInput.contains("对") ||
            userInput.contains("确认") || userInput.contains("没错") ||
            userInput.contains("好的") || userInput.contains("可以")) {
            info.isConfirmation = true;
        }

        Log.d(TAG, "后备提取结果: " + info.toJson());
    }

    /**
     * 验证目的地是否有效
     * 过滤掉明显的非地点词汇
     */
    private boolean isValidDestination(String destination, String originalInput) {
        if (destination == null || destination.isEmpty()) {
            return false;
        }

        // 无效的目的地模式
        String[] invalidPatterns = {
            "我国庆", "我国", "我们", "我想", "我要", "我要去", "我想去",
            "五一", "国庆", "春节", "清明", "端午", "中秋", "元旦",
            "下周", "明天", "后天", "周末", "假期"
        };

        for (String pattern : invalidPatterns) {
            if (destination.contains(pattern) || destination.equals(pattern)) {
                Log.d(TAG, "目的地验证失败: '" + destination + "' 包含无效模式 '" + pattern + "'");
                return false;
            }
        }

        // 检查destination是否是原始输入中的子串，且不是城市名
        // 如果destination只是"我国庆"这样的片段，则需要验证
        if (originalInput.contains(destination)) {
            // 检查是否是城市名（城市名通常较短且不含时间词）
            if (destination.length() <= 3 || isKnownCity(destination)) {
                return true;
            }
            // 其他情况需要更严格的验证
            return isKnownCity(destination);
        }

        return true;
    }

    /**
     * 检查是否是已知城市
     */
    private boolean isKnownCity(String name) {
        String[] knownCities = {"广州", "上海", "北京", "成都", "杭州", "深圳", "三亚", "厦门", "西安", "南京", 
            "苏州", "重庆", "武汉", "长沙", "青岛", "大连", "昆明", "大理", "丽江", "桂林", "九寨沟",
            "茂名", "湛江", "汕头", "珠海", "佛山", "东莞", "惠州", "中山", "江门", "肇庆", 
            "清远", "韶关", "河源", "梅州", "潮州", "揭阳", "汕尾", "阳江", "云浮",
            "福州", "泉州", "漳州", "宁德", "莆田", "南平", "三明", "龙岩",
            "海口", "琼海", "万宁", "文昌", "张家界", "岳阳", "衡阳", "株洲", "湘潭", 
            "郴州", "常德", "南昌", "九江", "景德镇", "上饶", "赣州", "吉安", "宜春", "抚州",
            "贵阳", "遵义", "安顺", "六盘水", "铜仁", "毕节",
            "南宁", "柳州", "北海", "梧州", "钦州", "防城港", "玉林", "百色", "贺州", 
            "河池", "来宾", "崇左", "香港", "澳门", "台北"};
        for (String city : knownCities) {
            if (city.equals(name)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从用户输入中提取出发日期/时间信息
     */
    private String extractStartDate(String userInput) {
        String[] holidays = {"国庆", "国庆节", "五一", "劳动节", "春节", "过年", "新年",
            "清明", "清明节", "端午", "端午节", "中秋", "中秋节", "元旦", "元旦节"};
        String[] timeWords = {"下周", "下个月", "明天", "后天", "周末", "假期"};

        for (String holiday : holidays) {
            if (userInput.contains(holiday)) {
                return holiday;
            }
        }

        for (String timeWord : timeWords) {
            if (userInput.contains(timeWord)) {
                return timeWord;
            }
        }

        return null;
    }

    /**
     * 从用户输入中提取预算金额
     * @param userInput 用户输入
     * @return 预算金额，如果没有提到则返回-1
     */
    public int extractBudget(String userInput) {
        if (userInput == null || userInput.isEmpty()) {
            return -1;
        }

        // 常见预算关键词模式
        // 模式1: "预算2000"、"预算2000元"、"预算两千"
        java.util.regex.Pattern pattern1 = java.util.regex.Pattern.compile("预算(\\d+)");
        java.util.regex.Matcher matcher1 = pattern1.matcher(userInput);
        if (matcher1.find()) {
            return Integer.parseInt(matcher1.group(1));
        }

        // 模式2: "2000元预算"、"两千元预算"
        java.util.regex.Pattern pattern2 = java.util.regex.Pattern.compile("(\\d+)元?预算");
        java.util.regex.Matcher matcher2 = pattern2.matcher(userInput);
        if (matcher2.find()) {
            return Integer.parseInt(matcher2.group(1));
        }

        // 模式3: "花费2000"、"费用2000"、"消费2000"
        java.util.regex.Pattern pattern3 = java.util.regex.Pattern.compile("(花费|费用|消费)(\\d+)");
        java.util.regex.Matcher matcher3 = pattern3.matcher(userInput);
        if (matcher3.find()) {
            return Integer.parseInt(matcher3.group(2));
        }

        // 模式4: "只有2000"、"大概2000"、"左右2000"
        java.util.regex.Pattern pattern4 = java.util.regex.Pattern.compile("(只有|大概|大概有|约|约莫)?(\\d+)元?(左右)?(的)?(钱|预算|花费)");
        java.util.regex.Matcher matcher4 = pattern4.matcher(userInput);
        if (matcher4.find()) {
            return Integer.parseInt(matcher4.group(2));
        }

        // 中文数字转换
        String[] chineseNumbers = {"零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十", "百", "千", "万"};
        String[] chineseUnits = {"十", "百", "千", "万"};

        // 模式5: "预算两千"、"预算三千块"
        java.util.regex.Pattern pattern5 = java.util.regex.Pattern.compile("预算([一二三四五六七八九十百千万]+)(块|元)?");
        java.util.regex.Matcher matcher5 = pattern5.matcher(userInput);
        if (matcher5.find()) {
            return parseChineseNumber(matcher5.group(1));
        }

        return -1;
    }

    /**
     * 解析中文数字
     */
    private int parseChineseNumber(String chineseNum) {
        if (chineseNum == null || chineseNum.isEmpty()) {
            return -1;
        }

        // 简单的中文数字映射
        java.util.Map<Character, Integer> numMap = new java.util.HashMap<>();
        numMap.put('零', 0); numMap.put('一', 1); numMap.put('二', 2); numMap.put('三', 3);
        numMap.put('四', 4); numMap.put('五', 5); numMap.put('六', 6); numMap.put('七', 7);
        numMap.put('八', 8); numMap.put('九', 9);

        java.util.Map<Character, Integer> unitMap = new java.util.HashMap<>();
        unitMap.put('十', 10); unitMap.put('百', 100); unitMap.put('千', 1000); unitMap.put('万', 10000);

        int result = 0;
        int temp = 0;

        for (char c : chineseNum.toCharArray()) {
            if (numMap.containsKey(c)) {
                temp = numMap.get(c);
            } else if (unitMap.containsKey(c)) {
                if (temp == 0) temp = 1; // "十" 单独使用时表示10
                result += temp * unitMap.get(c);
                temp = 0;
            }
        }
        result += temp;

        return result > 0 ? result : -1;
    }

    /**
     * 生成追问回复
     * @param missingField 缺失的字段
     * @param context 上下文信息
     * @return 追问文本
     */
    public String generateFollowUpQuestion(String missingField, String context) {
        // 预定义的追问模板
        switch (missingField) {
            case "destination":
                return "请问您想去哪个城市旅游呢？";
            case "destination_confirm":
                return "您是想去" + context + "旅游吗？请确认一下。";
            case "days":
                return "请问您计划玩几天呢？";
            case "travelMode":
                return "请问您偏好哪种出行方式？步行、公交还是自驾？";
            default:
                return "请问您还需要提供什么信息？";
        }
    }

    /**
     * 获取景点推荐
     * @param userInput 用户原始输入
     * @return 景点推荐字符串
     */
    public String getAttractions(String userInput) {
        return getAttractions(userInput, -1);
    }

    /**
     * 获取景点推荐（带预算限制）
     * @param userInput 用户原始输入
     * @param budget 预算金额，-1表示不限制
     * @return 景点推荐字符串
     */
    public String getAttractions(String userInput, int budget) {
        StringBuilder promptBuilder = new StringBuilder();
        promptBuilder.append("请根据用户的需求推荐热门景点。用户需求：「").append(userInput).append("」\n\n");
        promptBuilder.append("请先分析用户想去的目的地和天数，然后推荐该目的地的热门景点。\n");

        // 如果有预算限制，添加预算相关提示
        if (budget > 0) {
            promptBuilder.append(String.format("\n【重要】用户预算为%d元，请优先推荐门票价格合理或免费的景点。\n", budget));
            promptBuilder.append("如果门票价格较高的景点，请确保总体花费不会超出预算。\n");
        }

        promptBuilder.append("\n输出格式：景点名称(门票价格)，用顿号分隔。例如：故宫(60元)、天安门广场(免费)、颐和园(30元)\n");
        promptBuilder.append("免费景点标注\"免费\"，收费景点标注具体门票价格。");

        try {
            String response = callLLMApi(promptBuilder.toString());
            Log.d(TAG, "景点推荐结果(预算:" + budget + "): " + response);
            return response;
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("获取景点推荐失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从用户输入解析目的地
     * @param userInput 用户原始输入
     * @return 目的地
     */
    public String parseDestination(String userInput) {
        String prompt = String.format(
            "请从以下用户需求中提取旅游目的地城市名称，只返回城市名称，不要其他内容。\n" +
            "用户需求：「%s」", userInput
        );
        
        try {
            return callLLMApi(prompt).trim();
        } catch (IOException e) {
            e.printStackTrace();
            return "上海"; // 默认
        }
    }

    /**
     * 从用户输入解析天数
     * @param userInput 用户原始输入
     * @return 天数
     */
    public int parseDays(String userInput) {
        // 首先尝试通过节假日关键词匹配
        int holidayDays = extractDaysFromHoliday(userInput);
        if (holidayDays > 0) {
            Log.d(TAG, "从节假日关键词识别天数: " + holidayDays + "天");
            return holidayDays;
        }

        // 其次尝试从数字提取（如"三日游"、"3天"）
        int numericDays = extractDaysFromNumeric(userInput);
        if (numericDays > 0) {
            Log.d(TAG, "从数字识别天数: " + numericDays + "天");
            return numericDays;
        }

        // 最后使用 LLM 解析
        String prompt = String.format(
            "请从以下用户需求中提取旅游天数，只返回数字，不要其他内容。如果没有明确天数，返回3。\n" +
            "用户需求：「%s」", userInput
        );

        try {
            String result = callLLMApi(prompt).trim();
            // 提取数字
            result = result.replaceAll("[^0-9]", "");
            return result.isEmpty() ? 3 : Integer.parseInt(result);
        } catch (Exception e) {
            e.printStackTrace();
            return 3; // 默认3天
        }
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
        HOLIDAY_DAYS_MAP.put("元宵节", 1);
        HOLIDAY_DAYS_MAP.put("元宵", 1);
        HOLIDAY_DAYS_MAP.put("情人节", 1);
        HOLIDAY_DAYS_MAP.put("七夕", 1);
        HOLIDAY_DAYS_MAP.put("七夕节", 1);
        HOLIDAY_DAYS_MAP.put("圣诞节", 1);
        HOLIDAY_DAYS_MAP.put("圣诞", 1);
        HOLIDAY_DAYS_MAP.put("五一劳动节", 5);
        HOLIDAY_DAYS_MAP.put("五一假期", 5);
        HOLIDAY_DAYS_MAP.put("十一假期", 7);
        HOLIDAY_DAYS_MAP.put("春节假期", 7);
    }

    /**
     * 从用户输入中识别节假日关键词并返回对应天数
     * @param userInput 用户原始输入
     * @return 节假日对应的天数，未识别返回 -1
     */
    private int extractDaysFromHoliday(String userInput) {
        if (userInput == null || userInput.isEmpty()) {
            return -1;
        }

        // 遍历节假日映射表，检查是否包含关键词
        for (java.util.Map.Entry<String, Integer> entry : HOLIDAY_DAYS_MAP.entrySet()) {
            if (userInput.contains(entry.getKey())) {
                Log.d(TAG, "匹配到节假日关键词: " + entry.getKey() + " -> " + entry.getValue() + "天");
                return entry.getValue();
            }
        }

        return -1;
    }

    /**
     * 从用户输入中提取数字天数（如"三日游"、"3天"）
     * @param userInput 用户原始输入
     * @return 天数，未识别返回 -1
     */
    private int extractDaysFromNumeric(String userInput) {
        if (userInput == null || userInput.isEmpty()) {
            return -1;
        }

        // 中文数字映射
        java.util.Map<String, Integer> chineseNumbers = new java.util.HashMap<>();
        chineseNumbers.put("一", 1);
        chineseNumbers.put("二", 2);
        chineseNumbers.put("两", 2);
        chineseNumbers.put("三", 3);
        chineseNumbers.put("四", 4);
        chineseNumbers.put("五", 5);
        chineseNumbers.put("六", 6);
        chineseNumbers.put("七", 7);
        chineseNumbers.put("八", 8);
        chineseNumbers.put("九", 9);
        chineseNumbers.put("十", 10);

        // 匹配中文数字模式（如"三日游"、"两天一夜"）
        for (java.util.Map.Entry<String, Integer> entry : chineseNumbers.entrySet()) {
            // 匹配 "X天"、"X日"、"X日游"、"X天游" 等模式
            if (userInput.contains(entry.getKey() + "天") ||
                userInput.contains(entry.getKey() + "日游") ||
                userInput.contains(entry.getKey() + "天游") ||
                userInput.contains(entry.getKey() + "日行程")) {
                return entry.getValue();
            }
        }

        // 匹配阿拉伯数字模式（如"3天"、"5日游"）
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d+)\\s*[天日]");
        java.util.regex.Matcher matcher = pattern.matcher(userInput);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(1));
            } catch (NumberFormatException e) {
                // 忽略
            }
        }

        return -1;
    }

    /**
     * 生成旅游规划（默认驾车模式）
     * @param userInput 用户原始输入
     * @param attractions 景点列表
     * @param weatherData 天气数据
     * @return 旅游规划
     */
    public TravelPlan generateTravelPlan(String userInput, String attractions, WeatherData weatherData) {
        return generateTravelPlan(userInput, attractions, weatherData, TravelMode.DRIVING);
    }

    /**
     * 生成旅游规划
     * @param userInput 用户原始输入
     * @param attractions 景点列表
     * @param weatherData 天气数据
     * @param travelMode 出行方式
     * @return 旅游规划
     */
    public TravelPlan generateTravelPlan(String userInput, String attractions, WeatherData weatherData, TravelMode travelMode) {
        String weatherInfo = formatWeatherInfo(weatherData);

        // 先解析天数（优先使用节假日/数字识别，再使用LLM响应中的天数）
        int preDays = parseDays(userInput);
        Log.d(TAG, "预先解析天数: " + preDays + "天");

        // 解析预算
        int budget = extractBudget(userInput);
        Log.d(TAG, "解析预算: " + (budget > 0 ? budget + "元" : "未指定"));

        // 构建预算提示信息
        String budgetInfo = "";
        if (budget > 0) {
            budgetInfo = String.format("\n【预算限制】用户预算为%d元，请确保推荐景点和活动的总花费在预算范围内。\n" +
                "请优先选择免费或低价景点，并在输出中标注每个景点的门票价格。\n", budget);
        }

        String prompt = String.format(
            "请根据用户需求制定详细的旅游攻略。\n\n" +
            "用户需求：「%s」\n\n" +
            "参考景点：%s\n\n" +
            "天气情况：\n%s\n" +
            "%s" +
            "重要：请生成 %d 天的行程安排，每天都要有完整的行程。\n\n" +
            "请按照以下格式输出完整的旅游攻略：\n\n" +
            "【目的地介绍】\n" +
            "简要介绍目的地的特色和文化背景。\n\n" +
            "【当地活动推荐】\n" +
            "列出3-5个当地特色活动或体验，每个活动用序号标注，包含活动名称、大致花费和简要说明。\n" +
            "例如：1. 品尝当地特色美食 - 人均50-100元，推荐尝试xxx\n\n" +
            "【风土人情】\n" +
            "介绍当地的风俗习惯、注意事项、最佳旅游时间等实用信息。\n\n" +
            "【天气建议】\n" +
            "根据上述天气情况，给出穿衣建议和出行提示。\n\n" +
            "【预算估算】\n" +
            "请估算本次行程的总花费，包括门票、餐饮、交通等，确保在用户预算范围内。\n" +
            "格式：门票总计：约xxx元，餐饮预算：约xxx元/天，建议总预算：xxx元\n\n" +
            "【每日行程】\n" +
            "第1天：\n" +
            "上午：景点名称(门票价格) - 推荐理由\n" +
            "下午：景点名称(门票价格) - 推荐理由\n" +
            "晚上：景点名称(门票价格) - 推荐理由\n" +
            "第2天：\n" +
            "...\n" +
            "第%d天：\n" +
            "...\n\n" +
            "重要提示：\n" +
            "1. 每个景点必须标注门票价格，格式为\"景点名称(价格)\"，免费景点标注\"免费\"\n" +
            "2. 每个景点后面必须跟一个简短的推荐理由（10-20字）\n" +
            "例如：- 故宫(60元) - 皇家宫殿建筑群，感受明清皇家气派\n" +
            "     - 天安门广场(免费) - 国家象征，观看升旗仪式的绝佳地点\n\n" +
            "请确保输出格式规范，便于解析。必须包含完整的%d天行程。",
            userInput, attractions, weatherInfo, budgetInfo, preDays, preDays, preDays
        );

        try {
            String response = callLLMApi(prompt);
            // 使用 LLM 解析目的地城市名称（更准确）
            String destination = parseDestination(userInput);

            // 从响应中提取天数
            int responseDays = extractDaysFromResponse(response);

            // 优先使用预先解析的天数（节假日/数字识别更准确）
            // 只有当响应天数等于预解析天数时才使用响应天数（保持一致）
            // 如果响应天数与预解析天数不同，优先使用预解析天数
            int days = preDays;
            if (responseDays > 0 && responseDays == preDays) {
                days = responseDays;
            } else if (responseDays > 0 && responseDays != preDays) {
                // 响应天数与预解析不同，使用预解析天数（更可靠）
                Log.d(TAG, "响应天数(" + responseDays + ")与预解析天数(" + preDays + ")不同，使用预解析天数");
            }
            Log.d(TAG, "最终天数: preDays=" + preDays + ", responseDays=" + responseDays + ", 使用=" + days);

            return parseTravelPlan(destination, days, response, weatherData, travelMode, budget);
        } catch (IOException e) {
            e.printStackTrace();
            throw new RuntimeException("生成旅游规划失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从用户输入提取城市名（备用方法，简单关键词匹配）
     */
    private String extractCityFromInput(String userInput) {
        // 扩展城市列表，包含更多城市和景点
        String[] cities = {"广州", "上海", "北京", "成都", "杭州", "深圳", "三亚", "厦门", "西安", "南京", "苏州", "重庆", "武汉", "长沙", "青岛", "大连", "昆明", "大理", "丽江", "桂林", "九寨沟",
                "茂名", "湛江", "汕头", "珠海", "佛山", "东莞", "惠州", "中山", "江门", "肇庆", "清远", "韶关", "河源", "梅州", "潮州", "揭阳", "汕尾", "阳江", "云浮",
                "福州", "泉州", "漳州", "宁德", "莆田", "南平", "三明", "龙岩",
                "海口", "琼海", "万宁", "文昌",
                "张家界", "岳阳", "衡阳", "株洲", "湘潭", "郴州", "常德",
                "南昌", "九江", "景德镇", "上饶", "赣州", "吉安", "宜春", "抚州",
                "贵阳", "遵义", "安顺", "六盘水", "铜仁", "毕节",
                "南宁", "柳州", "北海", "梧州", "钦州", "防城港", "玉林", "百色", "贺州", "河池", "来宾", "崇左",
                "香港", "澳门", "台北"};

        // 首先检查是否整个输入就是一个城市名（短输入处理）
        String trimmedInput = userInput.trim();
        for (String city : cities) {
            if (trimmedInput.equals(city)) {
                Log.d(TAG, "短输入匹配城市名: " + city);
                return city;
            }
        }

        // 然后检查输入是否包含城市名
        for (String city : cities) {
            if (userInput.contains(city)) {
                return city;
            }
        }
        // 没有匹配到城市时返回 null，而不是默认城市
        return null;
    }

    /**
     * 从响应中提取天数
     */
    private int extractDaysFromResponse(String response) {
        if (response == null || response.isEmpty()) {
            return 3;
        }
        int count = 0;
        int index = 0;
        while ((index = response.indexOf("第", index)) != -1) {
            int endIndex = response.indexOf("天", index);
            if (endIndex != -1 && endIndex - index < 5) {
                count++;
            }
            index++;
        }
        return Math.max(count, 3);
    }

    /**
     * 调用 LLM API（阿里云通义千问）
     * @param prompt 提示词
     * @return API 响应
     */
    private String callLLMApi(String prompt) throws IOException {
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", ApiConfig.OPENAI_MODEL_NAME);
        
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        messages.add(message);
        
        requestBody.add("messages", messages);
        requestBody.addProperty("temperature", ApiConfig.OPENAI_TEMPERATURE);
        requestBody.addProperty("max_tokens", ApiConfig.OPENAI_MAX_OUTPUT_TOKENS);
        
        String url = ApiConfig.OPENAI_BASE_URL + "/chat/completions";
        
        Request request = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + ApiConfig.OPENAI_API_KEY)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toString(), JSON))
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                throw new IOException("API request failed with code " + response.code() + ": " + errorBody);
            }
            
            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            if (jsonResponse == null) {
                throw new IOException("Invalid JSON response from API");
            }

            JsonArray choices = jsonResponse.getAsJsonArray("choices");
            if (choices != null && choices.size() > 0) {
                JsonObject choice = choices.get(0).getAsJsonObject();
                JsonObject messageObj = choice.getAsJsonObject("message");
                if (messageObj != null && messageObj.has("content") && !messageObj.get("content").isJsonNull()) {
                    return messageObj.get("content").getAsString();
                }
            }

            throw new IOException("Empty response from API");
        }
    }

    /**
     * 格式化天气信息
     * @param weatherData 天气数据
     * @return 格式化后的天气信息字符串
     */
    private String formatWeatherInfo(WeatherData weatherData) {
        if (weatherData == null || weatherData.getDailyWeathers() == null || weatherData.getDailyWeathers().isEmpty()) {
            return "天气数据暂不可用，请根据常识推荐合适的行程";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append(weatherData.getCity()).append("未来几天天气：\n");
        
        for (WeatherData.DailyWeather daily : weatherData.getDailyWeathers()) {
            sb.append(String.format("%s：%s，最高%d℃，最低%d℃\n",
                    daily.getDate(), daily.getCondition(), 
                    daily.getMaxTemp(), daily.getMinTemp()));
        }
        
        return sb.toString();
    }

    /**
     * 解析旅游规划
     * @param destination 目的地
     * @param days 天数
     * @param response LLM 响应
     * @param weatherData 天气数据
     * @param travelMode 出行方式
     * @return 旅游规划对象
     */
    private TravelPlan parseTravelPlan(String destination, int days, String response, WeatherData weatherData, TravelMode travelMode) {
        return parseTravelPlan(destination, days, response, weatherData, travelMode, -1);
    }

    /**
     * 解析旅游规划响应
     * @param destination 目的地
     * @param days 天数
     * @param response LLM响应
     * @param weatherData 天气数据
     * @param travelMode 出行方式
     * @param budget 预算，-1表示未指定
     * @return 旅游规划对象
     */
    private TravelPlan parseTravelPlan(String destination, int days, String response, WeatherData weatherData, TravelMode travelMode, int budget) {
        List<TravelPlan.DayPlan> dayPlans = new ArrayList<>();

        // 空响应保护
        if (response == null || response.isEmpty()) {
            Log.w(TAG, "LLM response is null or empty, creating default plan");
            TravelPlan plan = new TravelPlan(destination, days, new ArrayList<>(), weatherData);
            plan.setLocalActivities("请重新生成获取活动推荐");
            plan.setLocalCulture("请重新生成获取风土人情");
            plan.setWeatherSummary("天气数据暂不可用");
            plan.setDailyScheduleText("暂无行程安排");
            plan.setBudget(budget);
            return plan;
        }

        // 解析当地活动推荐
        String localActivities = extractSection(response, "【当地活动推荐】", "【风土人情】");
        Log.d(TAG, "当地活动: " + localActivities);

        // 解析风土人情
        String localCulture = extractSection(response, "【风土人情】", "【天气建议】");
        Log.d(TAG, "风土人情: " + localCulture);

        // 解析天气建议
        String weatherSummary = extractSection(response, "【天气建议】", "【预算估算】");
        // 如果没有预算估算部分，尝试解析到每日行程
        if (weatherSummary.isEmpty()) {
            weatherSummary = extractSection(response, "【天气建议】", "【每日行程】");
        }
        Log.d(TAG, "天气建议: " + weatherSummary);

        // 解析预算估算
        String budgetEstimate = extractSection(response, "【预算估算】", "【每日行程】");
        Log.d(TAG, "预算估算: " + budgetEstimate);

        // 提取完整的每日行程文本
        String dailyScheduleText = extractSection(response, "【每日行程】", null);
        // 如果没有结束标签，从【每日行程】开始到结尾
        if (dailyScheduleText.isEmpty()) {
            int startIndex = response.indexOf("【每日行程】");
            if (startIndex != -1) {
                dailyScheduleText = response.substring(startIndex + "【每日行程】".length()).trim();
            }
        }
        Log.d(TAG, "每日行程: " + dailyScheduleText);

        // 解析每日行程
        String[] daySections = response.split("第\\d+天[：:]");

        for (int i = 1; i <= days && i < daySections.length; i++) {
            List<TravelPlan.Attraction> dayAttractions = new ArrayList<>();
            String dayContent = daySections[i];

            String[] timeSlots = {"上午", "下午", "晚上"};

            for (int j = 0; j < timeSlots.length; j++) {
                if (dayContent.contains(timeSlots[j])) {
                    int start = dayContent.indexOf(timeSlots[j]) + timeSlots[j].length();
                    int end = dayContent.indexOf("\n", start);
                    if (end == -1) end = dayContent.length();

                    String attractionStr = dayContent.substring(start, end).trim();
                    if (attractionStr.contains("：")) {
                        attractionStr = attractionStr.substring(attractionStr.indexOf("：") + 1).trim();
                    }

                    String[] parts = attractionStr.split("[-—]");
                    String nameWithPrice = parts[0].trim();
                    String desc = parts.length > 1 ? parts[1].trim() : "";

                    // 解析门票价格
                    int ticketPrice = extractTicketPrice(nameWithPrice);
                    // 从名称中移除价格信息
                    String name = cleanAttractionName(nameWithPrice);

                    // 跳过非景点名称（如"游览结束"、"自由活动"等描述性文本）
                    if (shouldSkipAttraction(name)) {
                        continue;
                    }

                    // 获取真实坐标
                    double lat = 0;
                    double lng = 0;

                    if (aMapApiService != null) {
                        double[] coords = aMapApiService.geocode(name, destination);
                        if (coords != null) {
                            lat = coords[0];
                            lng = coords[1];
                        }
                    }

                    // 如果地理编码失败，使用默认坐标
                    if (lat == 0 && lng == 0) {
                        double[][] defaultCoords = getDefaultCoordinates(destination);
                        int coordIndex = (i - 1) * 3 + j;
                        if (coordIndex < defaultCoords.length) {
                            lat = defaultCoords[coordIndex][0];
                            lng = defaultCoords[coordIndex][1];
                        }
                        Log.w(TAG, "使用默认坐标: " + name);
                    }

                    TravelPlan.Attraction attraction = new TravelPlan.Attraction(name, desc, lat, lng, -1, ticketPrice);
                    dayAttractions.add(attraction);
                    Log.d(TAG, "景点: " + name + ", 门票: " + ticketPrice + "元");
                }
            }

            if (!dayAttractions.isEmpty()) {
                dayPlans.add(new TravelPlan.DayPlan(i, dayAttractions));
            }
        }

        if (dayPlans.isEmpty()) {
            throw new RuntimeException("无法解析旅游规划响应");
        }

        TravelPlan plan = new TravelPlan(destination, days, dayPlans, weatherData);
        plan.setLocalActivities(localActivities);
        plan.setLocalCulture(localCulture);
        plan.setWeatherSummary(weatherSummary);
        plan.setDailyScheduleText(dailyScheduleText);
        plan.setWeatherDetailText(formatWeatherInfo(weatherData));
        plan.setBudget(budget);
        plan.setDailyCostEstimate(budgetEstimate);

        // 计算总门票费用
        int totalTicketCost = plan.calculateTotalTicketCost();
        plan.setEstimatedTotalCost(totalTicketCost);
        Log.d(TAG, "总门票费用: " + totalTicketCost + "元, 用户预算: " + (budget > 0 ? budget + "元" : "未指定"));

        // 计算所有景点的通勤时间
        if (aMapApiService != null) {
            List<TravelPlan.Attraction> allAttractions = plan.getAttractions();
            aMapApiService.calculateCommuteTimes(allAttractions, travelMode, destination);
            Log.d(TAG, "通勤时间计算完成，出行方式: " + travelMode.getDisplayName());
        }

        return plan;
    }

    /**
     * 从景点名称中提取门票价格
     * @param nameWithPrice 包含价格的景点名称，如"故宫(60元)"、"天安门广场(免费)"
     * @return 门票价格，免费返回0，无法解析返回0
     */
    private int extractTicketPrice(String nameWithPrice) {
        if (nameWithPrice == null || nameWithPrice.isEmpty()) {
            return 0;
        }

        // 匹配 "(xxx元)" 或 "（xxx元）" 模式
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("[((]([^)）]+)[)）]");
        java.util.regex.Matcher matcher = pattern.matcher(nameWithPrice);
        if (matcher.find()) {
            String priceStr = matcher.group(1).trim();
            // 检查是否免费
            if (priceStr.contains("免费") || priceStr.contains("0元") || priceStr.equals("0")) {
                return 0;
            }
            // 提取数字
            java.util.regex.Pattern numPattern = java.util.regex.Pattern.compile("(\\d+)");
            java.util.regex.Matcher numMatcher = numPattern.matcher(priceStr);
            if (numMatcher.find()) {
                return Integer.parseInt(numMatcher.group(1));
            }
        }

        return 0;
    }

    /**
     * 清理景点名称，移除价格信息
     * @param nameWithPrice 包含价格的景点名称
     * @return 清理后的景点名称
     */
    private String cleanAttractionName(String nameWithPrice) {
        if (nameWithPrice == null || nameWithPrice.isEmpty()) {
            return "";
        }
        // 移除括号及其内容
        return nameWithPrice.replaceAll("[((][^)）]*[)）]", "").trim();
    }
    
    /**
     * 从响应中提取指定区块内容
     * @param response 完整响应
     * @param startTag 开始标签
     * @param endTag 结束标签
     * @return 区块内容
     */
    private String extractSection(String response, String startTag, String endTag) {
        if (response == null || startTag == null) {
            return "";
        }
        int startIndex = response.indexOf(startTag);
        if (startIndex == -1) {
            return "";
        }
        startIndex += startTag.length();

        int endIndex;
        if (endTag == null) {
            endIndex = response.length();
        } else {
            endIndex = response.indexOf(endTag, startIndex);
            if (endIndex == -1) {
                endIndex = response.length();
            }
        }

        return response.substring(startIndex, endIndex).trim();
    }

    /**
     * 判断是否应该跳过该"景点"（实际是描述性文本）
     * @param name 景点名称
     * @return true表示应该跳过
     */
    private boolean shouldSkipAttraction(String name) {
        if (name == null || name.isEmpty()) {
            return true;
        }
        
        // 跳过包含这些关键词的文本（通常是描述性内容而非景点名称）
        String[] skipKeywords = {
            "游览结束", "返程", "自由活动", "休息", "整理行囊",
            "早餐", "午餐", "晚餐", "用餐", "住宿", "入住",
            "出发", "抵达", "返回", "结束", "准备"
        };
        
        for (String keyword : skipKeywords) {
            if (name.contains(keyword)) {
                return true;
            }
        }
        
        // 跳过过长的名称（景点名称通常较短）
        if (name.length() > 20) {
            return true;
        }
        
        // 跳过包含句号、问号、感叹号的文本（通常是句子而非名称）
        if (name.contains("。") || name.contains("？") || name.contains("！") || name.contains("?") || name.contains("!")) {
            return true;
        }
        
        return false;
    }

    /**
     * 获取默认坐标
     * @param destination 目的地
     * @return 坐标数组
     */
    private double[][] getDefaultCoordinates(String destination) {
        switch (destination) {
            case "上海":
                return new double[][]{
                        {31.230416, 121.473701},
                        {31.230000, 121.474000},
                        {31.231000, 121.476000},
                        {31.239700, 121.499000},
                        {31.227200, 121.492000},
                        {31.224700, 121.484000},
                        {31.218000, 121.463000},
                        {31.239700, 121.508000},
                        {31.239700, 121.508000},
                        {31.220000, 121.540000},
                        {31.220000, 121.535000},
                        {31.231000, 121.476000}
                };
            default:
                return new double[][]{
                        {31.230416, 121.473701},
                        {31.230000, 121.474000},
                        {31.231000, 121.476000}
                };
        }
    }
}