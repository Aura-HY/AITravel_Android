package com.example.aitravelplanner.api;

import com.example.aitravelplanner.config.ApiConfig;
import com.example.aitravelplanner.model.TravelPlan;
import com.example.aitravelplanner.model.WeatherData;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import android.util.Log;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

public class SparkApiService {

    private OkHttpClient client;
    private Gson gson;
    private String responseContent;

    public SparkApiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    /**
     * 获取景点推荐
     * @param destination 目的地
     * @param days 天数
     * @return 景点推荐字符串
     */
    public String getAttractions(String destination, int days) {
        String prompt = String.format(
            "请为%s推荐%d日游的热门景点，只需要列出景点名称，用顿号分隔，不要其他内容。",
            destination, days
        );
        
        try {
            String response = callSparkApi(prompt);
            return response;
        } catch (Exception e) {
            e.printStackTrace();
            return getDefaultAttractions(destination);
        }
    }

    /**
     * 生成旅游规划
     * @param destination 目的地
     * @param days 天数
     * @param attractions 景点列表
     * @param weatherData 天气数据
     * @return 旅游规划
     */
    public TravelPlan generateTravelPlan(String destination, int days, String attractions, WeatherData weatherData) {
        String weatherInfo = formatWeatherInfo(weatherData);
        
        String prompt = String.format(
            "请为%s制定%d日游攻略，参考以下景点：%s\n\n" +
            "天气情况：%s\n\n" +
            "请按照以下格式输出每一天的行程安排：\n" +
            "第X天：\n" +
            "上午：景点名称 - 简短描述\n" +
            "下午：景点名称 - 简短描述\n" +
            "晚上：景点名称 - 简短描述\n\n" +
            "请确保输出格式规范，便于解析。",
            destination, days, attractions, weatherInfo
        );
        
        try {
            String response = callSparkApi(prompt);
            return parseTravelPlan(destination, days, response, weatherData);
        } catch (Exception e) {
            e.printStackTrace();
            return generateDefaultTravelPlan(destination, days, weatherData);
        }
    }

    /**
     * 调用讯飞星火API
     * @param prompt 提示词
     * @return API响应
     */
    private String callSparkApi(String prompt) throws Exception {
        Log.d("SparkApiService", "Starting API call with prompt: " + prompt);
        
        // 生成签名
        String authUrl = generateAuthUrl();
        Log.d("SparkApiService", "Generated Auth URL: " + authUrl);
        
        // 创建WebSocket连接
        final CountDownLatch latch = new CountDownLatch(1);
        responseContent = "";
        final String[] errorMessage = new String[1];
        
        Request request = new Request.Builder()
                .url(authUrl)
                .build();
        
        Log.d("SparkApiService", "Creating WebSocket connection...");
        client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, okhttp3.Response response) {
                Log.d("SparkApiService", "WebSocket connected: " + response.code());
                Log.d("SparkApiService", "Response headers: " + response.headers());
                
                // 发送请求
                JsonObject requestBody = new JsonObject();
                requestBody.add("header", createHeader());
                requestBody.add("parameter", createParameter());
                requestBody.add("payload", createPayload(prompt));
                
                String requestJson = requestBody.toString();
                Log.d("SparkApiService", "Sending request: " + requestJson);
                webSocket.send(requestJson);
                Log.d("SparkApiService", "Request sent successfully");
            }
            
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d("SparkApiService", "Received response: " + text);
                // 处理响应
                try {
                    JsonObject response = gson.fromJson(text, JsonObject.class);
                    
                    // 检查是否有错误
                    JsonObject header = response.getAsJsonObject("header");
                    if (header != null) {
                        int code = header.get("code").getAsInt();
                        String message = header.get("message").getAsString();
                        Log.d("SparkApiService", "Header code: " + code + ", message: " + message);
                        
                        if (code != 0) {
                            errorMessage[0] = "API error: " + code + " - " + message;
                            Log.e("SparkApiService", errorMessage[0]);
                            webSocket.close(1000, "API error");
                            latch.countDown();
                            return;
                        }
                    }
                    
                    JsonObject payload = response.getAsJsonObject("payload");
                    if (payload != null) {
                        JsonObject choices = payload.getAsJsonObject("choices");
                        if (choices != null) {
                            JsonArray textArray = choices.getAsJsonArray("text");
                            if (textArray != null && textArray.size() > 0) {
                                for (int i = 0; i < textArray.size(); i++) {
                                    JsonObject textObj = textArray.get(i).getAsJsonObject();
                                    String content = textObj.get("content").getAsString();
                                    Log.d("SparkApiService", "Received content chunk: " + content);
                                    responseContent += content;
                                }
                            }
                        }
                        
                        JsonObject status = payload.getAsJsonObject("status");
                        if (status != null) {
                            int code = status.get("code").getAsInt();
                            Log.d("SparkApiService", "Status code: " + code);
                            if (code == 2) {
                                // 会话结束
                                Log.d("SparkApiService", "Session ended - all data received");
                                webSocket.close(1000, "Session closed");
                                latch.countDown();
                            }
                        }
                    }
                } catch (Exception e) {
                    Log.e("SparkApiService", "Error processing response: " + e.getMessage());
                    e.printStackTrace();
                    errorMessage[0] = "Error processing response: " + e.getMessage();
                    latch.countDown();
                }
            }
            
            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                Log.d("SparkApiService", "WebSocket closing: code=" + code + ", reason=" + reason);
            }
            
            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                Log.d("SparkApiService", "WebSocket closed: code=" + code + ", reason=" + reason);
            }
            
            @Override
            public void onFailure(WebSocket webSocket, Throwable t, okhttp3.Response response) {
                Log.e("SparkApiService", "WebSocket failure: " + t.getMessage());
                t.printStackTrace();
                if (response != null) {
                    Log.e("SparkApiService", "Response code: " + response.code());
                    Log.e("SparkApiService", "Response headers: " + response.headers());
                }
                errorMessage[0] = "WebSocket failure: " + t.getMessage();
                latch.countDown();
            }
        });
        
        // 等待响应
        Log.d("SparkApiService", "Waiting for API response...");
        if (!latch.await(60, TimeUnit.SECONDS)) {
            String timeoutError = "API request timeout after 60 seconds";
            Log.e("SparkApiService", timeoutError);
            throw new IOException(timeoutError);
        }
        
        if (errorMessage[0] != null) {
            Log.e("SparkApiService", "API call failed: " + errorMessage[0]);
            throw new IOException(errorMessage[0]);
        }
        
        if (responseContent.isEmpty()) {
            String emptyResponseError = "Empty response from API";
            Log.e("SparkApiService", emptyResponseError);
            throw new IOException(emptyResponseError);
        }
        
        Log.d("SparkApiService", "API call successful. Final response: " + responseContent);
        return responseContent;
    }

    /**
     * 生成认证URL
     * @return 认证URL
     */
    private String generateAuthUrl() throws Exception {
        String host = "spark-api.xf-yun.com";
        String path = "/v4.0/chat";
        String method = "GET";
        // 按照官方文档要求，使用正确的时间戳格式
        String timestamp = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US).format(new Date());
        timestamp = timestamp.replaceAll("GMT", "UTC");
        
        // 生成签名
        String signature = generateSignature(method, path, timestamp, ApiConfig.SPARK_API_KEY, ApiConfig.SPARK_API_SECRET);
        
        // 构建认证URL，确保参数顺序和格式符合官方要求
        return "wss://" + host + path + "?host=" + host + "&date=" + timestamp + "&authorization=" + signature;
    }

    /**
     * 生成签名
     * @param method HTTP方法
     * @param path 请求路径
     * @param timestamp 时间戳
     * @param apiKey API Key
     * @param apiSecret API Secret
     * @return 签名
     */
    private String generateSignature(String method, String path, String timestamp, String apiKey, String apiSecret) throws Exception {
        String message = method + " " + path + "\n" + timestamp + "\n" + apiKey;
        byte[] key = apiSecret.getBytes(StandardCharsets.UTF_8);
        byte[] messageBytes = message.getBytes(StandardCharsets.UTF_8);
        
        // 使用HMAC-SHA256生成签名
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        javax.crypto.spec.SecretKeySpec secretKeySpec = new javax.crypto.spec.SecretKeySpec(key, "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] signatureBytes = mac.doFinal(messageBytes);
        
        // Base64编码
        String signature = Base64.getEncoder().encodeToString(signatureBytes);
        
        // 构建最终签名
        return Base64.getEncoder().encodeToString((apiKey + ":" + signature).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 创建请求头
     * @return 请求头
     */
    private JsonObject createHeader() {
        JsonObject header = new JsonObject();
        header.addProperty("app_id", ApiConfig.SPARK_APP_ID);
        header.addProperty("uid", "user123");
        return header;
    }

    /**
     * 创建请求参数
     * @return 请求参数
     */
    private JsonObject createParameter() {
        JsonObject parameter = new JsonObject();
        JsonObject chat = new JsonObject();
        // 确保domain参数与API版本匹配
        chat.addProperty("domain", "generalv4.0");
        // 按照官方文档要求设置参数
        chat.addProperty("temperature", ApiConfig.SPARK_TEMPERATURE);
        chat.addProperty("max_tokens", ApiConfig.SPARK_MAX_TOKENS);
        // 添加其他必要参数
        chat.addProperty("top_k", 4);
        parameter.add("chat", chat);
        return parameter;
    }

    /**
     * 创建请求载荷
     * @param prompt 提示词
     * @return 请求载荷
     */
    private JsonObject createPayload(String prompt) {
        JsonObject payload = new JsonObject();
        JsonObject message = new JsonObject();
        JsonArray text = new JsonArray();
        
        JsonObject userText = new JsonObject();
        userText.addProperty("role", "user");
        userText.addProperty("content", prompt);
        text.add(userText);
        
        message.add("text", text);
        payload.add("message", message);
        return payload;
    }

    /**
     * 格式化天气信息
     * @param weatherData 天气数据
     * @return 格式化后的天气信息字符串
     */
    private String formatWeatherInfo(WeatherData weatherData) {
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
     * @param response API响应
     * @param weatherData 天气数据
     * @return 旅游规划对象
     */
    private TravelPlan parseTravelPlan(String destination, int days, String response, WeatherData weatherData) {
        List<TravelPlan.DayPlan> dayPlans = new ArrayList<>();
        
        String[] daySections = response.split("第\\d+天[:：]");
        
        for (int i = 1; i <= days && i < daySections.length; i++) {
            List<TravelPlan.Attraction> dayAttractions = new ArrayList<>();
            String dayContent = daySections[i];
            
            String[] timeSlots = {"上午", "下午", "晚上"};
            double[][] defaultCoords = getDefaultCoordinates(destination);
            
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
                    String name = parts[0].trim();
                    String desc = parts.length > 1 ? parts[1].trim() : "";
                    
                    int coordIndex = (i - 1) * 3 + j;
                    double lat = coordIndex < defaultCoords.length ? defaultCoords[coordIndex][0] : 31.230416;
                    double lng = coordIndex < defaultCoords.length ? defaultCoords[coordIndex][1] : 121.473701;
                    
                    dayAttractions.add(new TravelPlan.Attraction(name, desc, lat, lng));
                }
            }
            
            if (!dayAttractions.isEmpty()) {
                dayPlans.add(new TravelPlan.DayPlan(i, dayAttractions));
            }
        }
        
        if (dayPlans.isEmpty()) {
            return generateDefaultTravelPlan(destination, days, weatherData);
        }
        
        return new TravelPlan(destination, days, dayPlans, weatherData);
    }

    /**
     * 获取默认景点
     * @param destination 目的地
     * @return 默认景点字符串
     */
    private String getDefaultAttractions(String destination) {
        switch (destination) {
            case "上海":
                return "上海博物馆、人民广场、南京步行街、外滩、豫园、新天地、田子坊、陆家嘴、东方明珠、世纪公园、上海科技馆、南京路";
            case "北京":
                return "故宫、天安门、八达岭长城、颐和园、天坛、圆明园、鸟巢、水立方、南锣鼓巷、什刹海、恭王府";
            case "成都":
                return "大熊猫繁育研究基地、武侯祠、锦里、宽窄巷子、都江堰、青城山、乐山大佛、峨眉山、春熙路、太古里";
            case "杭州":
                return "西湖、灵隐寺、千岛湖、宋城、雷峰塔、西溪湿地、九溪烟树、龙井村、河坊街、断桥";
            case "深圳":
                return "世界之窗、欢乐谷、东部华侨城、红树林、大小梅沙、梧桐山、莲花山、深圳湾公园、东门老街、海上世界";
            default:
                return "上海博物馆、人民广场、南京步行街、外滩";
        }
    }

    /**
     * 生成默认旅游规划
     * @param destination 目的地
     * @param days 天数
     * @param weatherData 天气数据
     * @return 默认旅游规划
     */
    private TravelPlan generateDefaultTravelPlan(String destination, int days, WeatherData weatherData) {
        List<TravelPlan.DayPlan> dayPlans = new ArrayList<>();
        
        for (int i = 1; i <= days; i++) {
            List<TravelPlan.Attraction> dayAttractions = new ArrayList<>();
            
            switch (destination) {
                case "上海":
                    switch (i) {
                        case 1:
                            dayAttractions.add(new TravelPlan.Attraction("上海博物馆", "了解中国历史与文化", 31.230416, 121.473701));
                            dayAttractions.add(new TravelPlan.Attraction("人民广场", "感受上海的城市气息", 31.230000, 121.474000));
                            dayAttractions.add(new TravelPlan.Attraction("南京步行街", "欣赏繁华的商业街", 31.231000, 121.476000));
                            dayAttractions.add(new TravelPlan.Attraction("外滩", "感受百年上海的风情", 31.239700, 121.499000));
                            break;
                        case 2:
                            dayAttractions.add(new TravelPlan.Attraction("豫园", "上海著名的古典园林", 31.227200, 121.492000));
                            dayAttractions.add(new TravelPlan.Attraction("新天地", "体验上海的夜生活", 31.224700, 121.484000));
                            dayAttractions.add(new TravelPlan.Attraction("田子坊", "文艺小资聚集地", 31.218000, 121.463000));
                            dayAttractions.add(new TravelPlan.Attraction("陆家嘴", "上海的金融中心", 31.239700, 121.508000));
                            break;
                        case 3:
                            dayAttractions.add(new TravelPlan.Attraction("东方明珠", "上海的地标建筑", 31.239700, 121.508000));
                            dayAttractions.add(new TravelPlan.Attraction("世纪公园", "享受绿色空间", 31.220000, 121.540000));
                            dayAttractions.add(new TravelPlan.Attraction("上海科技馆", "科普教育基地", 31.220000, 121.535000));
                            dayAttractions.add(new TravelPlan.Attraction("南京路", "购物天堂", 31.231000, 121.476000));
                            break;
                    }
                    break;
                default:
                    dayAttractions.add(new TravelPlan.Attraction("景点1", "描述", 31.230416, 121.473701));
                    dayAttractions.add(new TravelPlan.Attraction("景点2", "描述", 31.230000, 121.474000));
                    break;
            }
            
            dayPlans.add(new TravelPlan.DayPlan(i, dayAttractions));
        }
        
        return new TravelPlan(destination, days, dayPlans, weatherData);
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
