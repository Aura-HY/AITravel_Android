package com.example.aitravelplanner.api;

import android.content.Context;
import android.util.Log;

import com.example.aitravelplanner.config.ApiConfig;
import com.example.aitravelplanner.model.WeatherData;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.bouncycastle.asn1.edec.EdECObjectIdentifiers;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import org.bouncycastle.asn1.x509.AlgorithmIdentifier;
import org.bouncycastle.crypto.Signer;
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters;
import org.bouncycastle.crypto.signers.Ed25519Signer;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class WeatherApiService {

    private static final String TAG = "WeatherApiService";
    
    private OkHttpClient client;
    private Gson gson;
    private Context context;
    private Ed25519PrivateKeyParameters privateKeyParams;
    private long tokenExpireTime = 0;
    private String cachedToken = null;

    static {
        // 注册 BouncyCastle Provider
        Security.addProvider(new BouncyCastleProvider());
    }

    public WeatherApiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    /**
     * 设置 Context（用于读取 assets 中的私钥文件）
     */
    public void setContext(Context context) {
        this.context = context;
    }

    /**
     * 获取天气信息
     * @param city 城市名称
     * @return 天气数据
     */
    public WeatherData getWeather(String city) {
        if ("qweather".equals(ApiConfig.WEATHER_PROVIDER)) {
            return getQWeatherData(city);
        } else {
            return getOpenWeatherData(city);
        }
    }

    /**
     * 获取实时天气信息
     * @param city 城市名称
     * @return 实时天气数据
     */
    public WeatherData getCurrentWeather(String city) {
        if ("qweather".equals(ApiConfig.WEATHER_PROVIDER)) {
            return getQWeatherCurrentData(city);
        } else {
            return getOpenWeatherCurrentData(city);
        }
    }

    /**
     * 使用和风天气 API 获取实时天气数据
     * @param city 城市名称
     * @return 实时天气数据
     */
    private WeatherData getQWeatherCurrentData(String city) {
        try {
            String locationId = getQWeatherLocationId(city);
            if (locationId != null) {
                return fetchQWeatherCurrentData(locationId, city);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取和风实时天气数据失败: " + e.getMessage(), e);
        }

        Log.w(TAG, "实时天气数据获取失败，返回空数据");
        return createEmptyCurrentWeatherData(city);
    }

    /**
     * 获取和风天气实时数据
     * @param locationId Location ID
     * @param city 城市名称
     * @return 实时天气数据
     */
    private WeatherData fetchQWeatherCurrentData(String locationId, String city) throws IOException {
        String apiKey = ApiConfig.QWEATHER_API_KEY;
        String url = "https://" + ApiConfig.QWEATHER_API_HOST + "/v7/weather/now?location=" + locationId + "&key=" + apiKey;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("和风实时天气 API 请求失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            // 检查响应状态码
            if (jsonResponse.has("code")) {
                String code = jsonResponse.get("code").getAsString();
                if (!"200".equals(code)) {
                    Log.e(TAG, "和风实时天气API错误码: " + code);
                    throw new IOException("和风实时天气API错误: " + code);
                }
            }

            if (jsonResponse.has("now")) {
                JsonObject now = jsonResponse.getAsJsonObject("now");
                WeatherData.CurrentWeather currentWeather = new WeatherData.CurrentWeather();

                currentWeather.setCondition(now.has("text") ? now.get("text").getAsString() : "未知");
                currentWeather.setTemperature(now.has("temp") ? now.get("temp").getAsInt() : 0);
                currentWeather.setHumidity(now.has("humidity") ? now.get("humidity").getAsInt() : 0);
                currentWeather.setWindSpeed(now.has("windSpeed") ? now.get("windSpeed").getAsInt() : 0);
                currentWeather.setWindDirection(now.has("windDir") ? now.get("windDir").getAsString() : "");
                currentWeather.setFeelsLike(now.has("feelsLike") ? now.get("feelsLike").getAsInt() : 0);
                currentWeather.setVisibility(now.has("vis") ? now.get("vis").getAsInt() : 0);
                currentWeather.setPressure(now.has("pressure") ? now.get("pressure").getAsInt() : 0);
                currentWeather.setUpdateTime(now.has("obsTime") ? now.get("obsTime").getAsString() : "");

                Log.d(TAG, "成功获取" + city + "实时天气: " + currentWeather.toDescription());
                return new WeatherData(city, currentWeather);
            }
        }

        throw new IOException("无法解析实时天气数据响应");
    }

    /**
     * 使用 OpenWeather API 获取实时天气数据
     * @param city 城市名称
     * @return 实时天气数据
     */
    private WeatherData getOpenWeatherCurrentData(String city) {
        try {
            String url = ApiConfig.OPENWEATHER_BASE_URL + "/weather?q=" + city +
                        "&appid=" + ApiConfig.OPENWEATHER_API_KEY +
                        "&units=metric";

            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.w(TAG, "OpenWeather 实时天气 API 请求失败: " + response.code());
                    return createEmptyCurrentWeatherData(city);
                }

                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

                WeatherData.CurrentWeather currentWeather = new WeatherData.CurrentWeather();

                // 解析天气状况
                if (jsonResponse.has("weather")) {
                    JsonArray weatherArray = jsonResponse.getAsJsonArray("weather");
                    if (weatherArray.size() > 0) {
                        String condition = weatherArray.get(0).getAsJsonObject().get("main").getAsString();
                        currentWeather.setCondition(condition);
                    }
                }

                // 解析温度、湿度等
                if (jsonResponse.has("main")) {
                    JsonObject main = jsonResponse.getAsJsonObject("main");
                    currentWeather.setTemperature(main.get("temp").getAsInt());
                    currentWeather.setHumidity(main.get("humidity").getAsInt());
                    if (main.has("feels_like")) {
                        currentWeather.setFeelsLike(main.get("feels_like").getAsInt());
                    }
                    if (main.has("pressure")) {
                        currentWeather.setPressure(main.get("pressure").getAsInt());
                    }
                }

                // 解析风速和风向
                if (jsonResponse.has("wind")) {
                    JsonObject wind = jsonResponse.getAsJsonObject("wind");
                    currentWeather.setWindSpeed((int) wind.get("speed").getAsDouble());
                    if (wind.has("deg")) {
                        int deg = wind.get("deg").getAsInt();
                        currentWeather.setWindDirection(degToDirection(deg));
                    }
                }

                // 解析能见度
                if (jsonResponse.has("visibility")) {
                    currentWeather.setVisibility(jsonResponse.get("visibility").getAsInt() / 1000);
                }

                Log.d(TAG, "成功获取" + city + "OpenWeather实时天气");
                return new WeatherData(city, currentWeather);
            }
        } catch (IOException e) {
            Log.e(TAG, "获取 OpenWeather 实时天气数据失败", e);
        }

        return createEmptyCurrentWeatherData(city);
    }

    /**
     * 风向角度转换为方向文字
     */
    private String degToDirection(int deg) {
        String[] directions = {"北", "东北", "东", "东南", "南", "西南", "西", "西北"};
        int index = (int) Math.round(deg / 45.0) % 8;
        return directions[index];
    }

    /**
     * 创建空实时天气数据
     */
    private WeatherData createEmptyCurrentWeatherData(String city) {
        WeatherData.CurrentWeather currentWeather = new WeatherData.CurrentWeather();
        currentWeather.setCondition("未知");
        currentWeather.setTemperature(0);
        currentWeather.setHumidity(0);
        return new WeatherData(city, currentWeather);
    }

    /**
     * 使用和风天气 API 获取天气数据
     * @param city 城市名称
     * @return 天气数据
     */
    private WeatherData getQWeatherData(String city) {
        try {
            String locationId = getQWeatherLocationId(city);
            if (locationId != null) {
                return fetchQWeatherData(locationId, city);
            }
        } catch (Exception e) {
            Log.e(TAG, "获取和风天气数据失败: " + e.getMessage(), e);
        }

        // API 失败时返回空天气数据，不阻塞流程
        Log.w(TAG, "天气数据获取失败，使用空数据继续");
        return createEmptyWeatherData(city);
    }

    /**
     * 创建空天气数据
     */
    private WeatherData createEmptyWeatherData(String city) {
        List<WeatherData.DailyWeather> dailyWeathers = new ArrayList<>();
        // 返回空列表，LLM 会自行处理
        return new WeatherData(city, dailyWeathers);
    }

    /**
     * 使用 OpenWeather API 获取天气数据
     * @param city 城市名称
     * @return 天气数据
     */
    private WeatherData getOpenWeatherData(String city) {
        try {
            String url = ApiConfig.OPENWEATHER_BASE_URL + "/forecast?q=" + city + 
                        "&appid=" + ApiConfig.OPENWEATHER_API_KEY + 
                        "&units=metric&cnt=5";
            
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.w(TAG, "OpenWeather API 请求失败: " + response.code());
                    return createEmptyWeatherData(city);
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                
                if (jsonResponse.has("list")) {
                    JsonArray list = jsonResponse.getAsJsonArray("list");
                    List<WeatherData.DailyWeather> dailyWeathers = new ArrayList<>();
                    
                    for (int i = 0; i < list.size(); i++) {
                        JsonObject item = list.get(i).getAsJsonObject();
                        JsonObject main = item.getAsJsonObject("main");
                        JsonArray weather = item.getAsJsonArray("weather");
                        
                        String date = item.get("dt_txt").getAsString().split(" ")[0];
                        int maxTemp = main.get("temp_max").getAsInt();
                        int minTemp = main.get("temp_min").getAsInt();
                        String condition = weather.size() > 0 ? 
                                weather.get(0).getAsJsonObject().get("main").getAsString() : "Unknown";
                        
                        dailyWeathers.add(new WeatherData.DailyWeather(date, maxTemp, minTemp, condition));
                    }
                    
                    return new WeatherData(city, dailyWeathers);
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "获取 OpenWeather 数据失败", e);
        }
        
        return createEmptyWeatherData(city);
    }

    /**
     * 获取和风天气城市 Location ID
     * @param city 城市名称
     * @return Location ID
     */
    private String getQWeatherLocationId(String city) throws IOException {
        String apiKey = ApiConfig.QWEATHER_API_KEY;
        String url = "https://" + ApiConfig.QWEATHER_API_HOST + "/geo/v2/city/lookup?location=" + city + "&key=" + apiKey;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                Log.w(TAG, "获取城市ID失败: HTTP " + response.code());
                return null;
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            if (responseBody.isEmpty()) {
                Log.e(TAG, "城市查询响应体为空");
                return null;
            }

            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            if (jsonResponse == null) {
                Log.e(TAG, "城市查询JSON解析失败");
                return null;
            }

            // 检查响应状态码
            if (jsonResponse.has("code")) {
                String code = jsonResponse.get("code").getAsString();
                if (!"200".equals(code)) {
                    Log.e(TAG, "和风天气API错误码: " + code);
                    return null;
                }
            }

            if (jsonResponse.has("location")) {
                JsonArray locations = jsonResponse.getAsJsonArray("location");
                if (locations.size() > 0) {
                    return locations.get(0).getAsJsonObject().get("id").getAsString();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "城市查询请求异常: " + e.getMessage(), e);
        }

        Log.w(TAG, "未找到城市: " + city);
        return null;
    }

    /**
     * 获取和风天气数据
     * @param locationId Location ID
     * @param city 城市名称
     * @return 天气数据
     */
    private WeatherData fetchQWeatherData(String locationId, String city) throws IOException {
        String apiKey = ApiConfig.QWEATHER_API_KEY;
        String url = "https://" + ApiConfig.QWEATHER_API_HOST + "/v7/weather/3d?location=" + locationId + "&key=" + apiKey;

        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                throw new IOException("和风天气 API 请求失败: " + response.code());
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);

            // 检查响应状态码
            if (jsonResponse.has("code")) {
                String code = jsonResponse.get("code").getAsString();
                if (!"200".equals(code)) {
                    Log.e(TAG, "和风天气API错误码: " + code);
                    throw new IOException("和风天气API错误: " + code);
                }
            }

            if (jsonResponse.has("daily")) {
                JsonArray dailyArray = jsonResponse.getAsJsonArray("daily");
                List<WeatherData.DailyWeather> dailyWeathers = new ArrayList<>();

                for (int i = 0; i < dailyArray.size(); i++) {
                    JsonObject daily = dailyArray.get(i).getAsJsonObject();
                    String date = daily.get("fxDate").getAsString();
                    String condition = daily.get("textDay").getAsString();
                    int maxTemp = daily.get("tempMax").getAsInt();
                    int minTemp = daily.get("tempMin").getAsInt();

                    dailyWeathers.add(new WeatherData.DailyWeather(date, maxTemp, minTemp, condition));
                }

                Log.d(TAG, "成功获取" + city + "天气数据: " + dailyArray.size() + "天");
                return new WeatherData(city, dailyWeathers);
            }
        }

        throw new IOException("无法解析天气数据响应");
    }

    /**
     * 获取 JWT Token（带缓存）
     */
    private String getJwtToken() {
        // 检查缓存的 token 是否有效（提前 5 分钟刷新）
        if (cachedToken != null && System.currentTimeMillis() < tokenExpireTime - 5 * 60 * 1000) {
            Log.d(TAG, "使用缓存的 JWT Token");
            return cachedToken;
        }

        try {
            Log.d(TAG, "开始生成新的 JWT Token");
            cachedToken = generateJwtToken();
            // Token 有效期 1 小时
            tokenExpireTime = System.currentTimeMillis() + 60 * 60 * 1000;
            Log.d(TAG, "JWT Token 生成成功");
            return cachedToken;
        } catch (Exception e) {
            Log.e(TAG, "生成 JWT Token 失败: " + e.getMessage(), e);
            return null;
        }
    }

    /**
     * 生成和风天气 JWT Token
     */
    private String generateJwtToken() throws Exception {
        if (!loadPrivateKey()) {
            Log.w(TAG, "私钥未加载，跳过 JWT 认证");
            return null;
        }

        // JWT Header
        Map<String, String> header = new HashMap<>();
        header.put("alg", "EdDSA");
        header.put("kid", ApiConfig.QWEATHER_JWT_KEY_ID);

        // JWT Payload
        long now = System.currentTimeMillis() / 1000;
        Map<String, Object> payload = new HashMap<>();
        payload.put("sub", ApiConfig.QWEATHER_JWT_PROJECT_ID);
        payload.put("iat", now);
        payload.put("exp", now + 3600); // 1 小时有效

        // 编码 Header 和 Payload
        String headerJson = gson.toJson(header);
        String payloadJson = gson.toJson(payload);
        
        String encodedHeader = base64UrlEncode(headerJson.getBytes(StandardCharsets.UTF_8));
        String encodedPayload = base64UrlEncode(payloadJson.getBytes(StandardCharsets.UTF_8));
        
        // 使用 BouncyCastle Ed25519 签名
        String signingInput = encodedHeader + "." + encodedPayload;
        
        Signer signer = new Ed25519Signer();
        signer.init(true, privateKeyParams);
        signer.update(signingInput.getBytes(StandardCharsets.UTF_8), 0, signingInput.getBytes(StandardCharsets.UTF_8).length);
        byte[] signature = signer.generateSignature();
        
        String encodedSignature = base64UrlEncode(signature);
        
        return signingInput + "." + encodedSignature;
    }

    /**
     * 加载 Ed25519 私钥
     */
    private boolean loadPrivateKey() {
        if (privateKeyParams != null) {
            Log.d(TAG, "私钥已加载");
            return true;
        }

        try {
            Log.d(TAG, "开始加载私钥...");
            String pemContent = readPrivateKeyFile();
            if (pemContent == null) {
                Log.w(TAG, "无法读取私钥文件");
                return false;
            }

            Log.d(TAG, "私钥文件内容长度: " + pemContent.length());
            
            // 移除 PEM 头尾和换行符
            String privateKeyPEM = pemContent
                    .replace("-----BEGIN PRIVATE KEY-----", "")
                    .replace("-----END PRIVATE KEY-----", "")
                    .replaceAll("\\s", "");
            
            byte[] keyBytes = Base64.getDecoder().decode(privateKeyPEM);
            
            // 使用 BouncyCastle 解析 PKCS#8 Ed25519 私钥
            PrivateKeyInfo privateKeyInfo = PrivateKeyInfo.getInstance(keyBytes);
            byte[] encodedKey = privateKeyInfo.getPrivateKey().getOctets();
            
            // Ed25519 私钥是 32 字节的种子
            privateKeyParams = new Ed25519PrivateKeyParameters(encodedKey, 0);
            
            Log.d(TAG, "Ed25519 私钥加载成功");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "加载私钥失败", e);
            return false;
        }
    }

    /**
     * 读取私钥文件（支持多种路径）
     */
    private String readPrivateKeyFile() {
        // 尝试从 Context assets 读取
        if (context != null) {
            Log.d(TAG, "尝试从 assets 读取私钥文件...");
            try {
                InputStream is = context.getAssets().open("secrets/ed25519-private.pem");
                BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                Log.d(TAG, "从 assets 读取私钥成功");
                return sb.toString();
            } catch (IOException e) {
                Log.e(TAG, "无法从 assets 读取私钥文件: " + e.getMessage());
            }
        } else {
            Log.w(TAG, "Context 为 null，无法从 assets 读取");
        }

        // 尝试从文件系统读取
        try {
            java.io.File file = new java.io.File(ApiConfig.QWEATHER_JWT_PRIVATE_KEY_PATH);
            Log.d(TAG, "尝试从文件系统读取: " + file.getAbsolutePath() + ", 存在: " + file.exists());
            if (file.exists()) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        new java.io.FileInputStream(file), StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                reader.close();
                return sb.toString();
            }
        } catch (IOException e) {
            Log.d(TAG, "无法从文件系统读取私钥文件: " + e.getMessage());
        }

        return null;
    }

    /**
     * Base64 URL 安全编码
     */
    private String base64UrlEncode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }
}
