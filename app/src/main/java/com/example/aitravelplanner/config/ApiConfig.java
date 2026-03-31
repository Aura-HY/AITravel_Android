package com.example.aitravelplanner.config;

/**
 * API 配置管理类
 * 集中管理所有 API 相关配置项
 */
public class ApiConfig {

    // ============ 讯飞星火认知大模型配置 ============
    public static final String SPARK_APP_ID = "YOUR_SPARK_APP_ID";  // 请替换为实际的AppID
    public static final String SPARK_API_KEY = "";
    public static final String SPARK_API_SECRET = "";
    public static final String SPARK_BASE_URL = "";
    public static final String SPARK_MODEL_NAME = "Spark Ultra-32K";
    public static final int SPARK_MAX_TOKENS = 32000;
    public static final float SPARK_TEMPERATURE = 0.7f;

    // ============ 和风天气 API 配置 ============
    public static final String WEATHER_PROVIDER = "qweather";
    
    // 和风天气配置
    // API Key 认证方式（推荐）
    // 注意：请使用控制台中显示的专属 API Host
    public static final String QWEATHER_API_HOST = "";
    public static final String QWEATHER_API_KEY = "";

    // JWT 认证方式（备用，适合商业版）
    public static final String QWEATHER_JWT_PROJECT_ID = "";
    public static final String QWEATHER_JWT_KEY_ID = "";
    public static final String QWEATHER_JWT_PRIVATE_KEY_PATH = "";
    
    // OpenWeather 配置（备用）
    public static final String OPENWEATHER_BASE_URL = "";
    public static final String OPENWEATHER_API_KEY = "";

    // ============ 智谱 AI (GLM) 配置 ============
    // 智谱 AI 提供兼容 OpenAI 格式的 API
    // 获取 API Key：https://open.bigmodel.cn
    public static final String OPENAI_BASE_URL = "";
    public static final String OPENAI_API_KEY = "YOUR_OPENAI_API_KEY";
    public static final String OPENAI_MODEL_NAME = "glm-4-flash";  // 可选: glm-4, glm-4-flash, glm-4-plus
    public static final float OPENAI_TEMPERATURE = 0.7f;
    public static final int OPENAI_MAX_OUTPUT_TOKENS = 4096;

    // ============ 高德地图 API 配置 ============
    // Android SDK Key（用于地图显示和定位）
    public static final String AMAP_API_KEY = "";
    // Security JS Code（高德地图安全密钥）
    public static final String AMAP_SECURITY_JS_CODE = "";
    // Web API Key（用于地理编码服务）
    public static final String AMAP_WEB_API_KEY = "";
    public static final String AMAP_BASE_URL = "";

    // ============ Java 后端服务配置 ============
    public static final String JAVA_SERVICE_URL = "http://localhost:8290";
    public static final String JAVA_SERVICE_INTERNAL_TOKEN = "YOUR_INTERNAL_TOKEN";  // 内部服务认证令牌，确保安全通信

    // ============ Agent 服务配置 ============
    public static final String AGENT_SERVICE_URL = "http://localhost:8291";
    public static final int AGENT_PORT = 8291;
    public static final String AGENT_HOST = "0.0.0.0";

    // ============ 同程旅行 API 配置 ============
    // 同程旅行开放平台：https://open.ly.com/
    // 注意：AppSecret 必须存储在安全位置，此处仅作示例
    // 生产环境请使用 BuildConfig 或 secure properties
    public static final String TONGCHENG_BASE_URL = "";
    public static final String TONGCHENG_APP_ID = "YOUR_TONGCHENG_APP_ID";  // 请替换为实际的AppID
    public static final String TONGCHENG_APP_SECRET = "YOUR_TONGCHENG_APP_SECRET";  // 请替换为实际的AppSecret
    public static final int TONGCHENG_CONNECT_TIMEOUT = 30;
    public static final int TONGCHENG_READ_TIMEOUT = 60;

    // ============ 日志配置 ============
    public static final String LOG_LEVEL = "INFO";
    public static final String LOG_DIR = "./logs";
    public static final int LOG_RETENTION_DAYS = 7;

    // ============ 网络超时配置 ============
    public static final int CONNECT_TIMEOUT = 30;
    public static final int READ_TIMEOUT = 60;
    public static final int WRITE_TIMEOUT = 30;

    private ApiConfig() {
    }
}