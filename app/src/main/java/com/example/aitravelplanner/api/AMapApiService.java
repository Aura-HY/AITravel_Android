package com.example.aitravelplanner.api;

import android.util.Log;

import com.example.aitravelplanner.config.ApiConfig;
import com.example.aitravelplanner.model.RouteData;
import com.example.aitravelplanner.model.TravelMode;
import com.example.aitravelplanner.model.TravelPlan;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class AMapApiService {

    private static final String TAG = "AMapApiService";
    private static final long MIN_REQUEST_INTERVAL_MS = 200; // 最小请求间隔200ms，避免QPS限制
    private static final Object rateLimitLock = new Object(); // 同步锁
    private static long lastRequestTime = 0; // 静态变量，所有实例共享

    private OkHttpClient client;
    private Gson gson;

    public AMapApiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    /**
     * 地理编码：根据地址名称获取经纬度坐标
     * @param address 地址名称（如"故宫"）
     * @param city 城市名称（可选，用于限定搜索范围）
     * @return double数组 [latitude, longitude]，失败返回 null
     */
    public double[] geocode(String address, String city) {
        try {
            // 使用同步锁控制请求频率，避免QPS限制
            synchronized (rateLimitLock) {
                long now = System.currentTimeMillis();
                long elapsed = now - lastRequestTime;
                if (elapsed < MIN_REQUEST_INTERVAL_MS) {
                    Thread.sleep(MIN_REQUEST_INTERVAL_MS - elapsed);
                }
                lastRequestTime = System.currentTimeMillis();
            }

            StringBuilder urlBuilder = new StringBuilder();
            urlBuilder.append(ApiConfig.AMAP_BASE_URL)
                    .append("/geocode/geo?key=").append(ApiConfig.AMAP_WEB_API_KEY)
                    .append("&address=").append(java.net.URLEncoder.encode(address, "UTF-8"));

            if (city != null && !city.isEmpty()) {
                urlBuilder.append("&city=").append(java.net.URLEncoder.encode(city, "UTF-8"));
            }

            String url = urlBuilder.toString();
            Log.d(TAG, "地理编码请求: " + address + ", 城市: " + city);
            
            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();
            
            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.w(TAG, "地理编码请求失败: " + response.code());
                    return null;
                }
                
                String responseBody = response.body().string();
                JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
                
                // 检查状态
                String status = jsonResponse.get("status").getAsString();
                if (!"1".equals(status)) {
                    Log.w(TAG, "地理编码API返回错误: " + jsonResponse.get("info").getAsString());
                    return null;
                }
                
                JsonArray geocodes = jsonResponse.getAsJsonArray("geocodes");
                if (geocodes != null && geocodes.size() > 0) {
                    JsonObject geocode = geocodes.get(0).getAsJsonObject();
                    String location = geocode.get("location").getAsString();
                    String[] coords = location.split(",");
                    if (coords.length == 2) {
                        double longitude = Double.parseDouble(coords[0]);
                        double latitude = Double.parseDouble(coords[1]);
                        Log.d(TAG, "地理编码成功: " + address + " -> (" + latitude + ", " + longitude + ")");
                        return new double[]{latitude, longitude};
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "地理编码异常: " + e.getMessage(), e);
        }
        
        return null;
    }

    /**
     * 计算两个坐标点之间的通勤时间
     * @param originLat 起点纬度
     * @param originLng 起点经度
     * @param destLat 终点纬度
     * @param destLng 终点经度
     * @param travelMode 出行方式
     * @param city 城市名称（公交路线需要）
     * @return 通勤时间（分钟），失败返回 -1
     */
    public int calculateCommuteTime(double originLat, double originLng, double destLat, double destLng, 
                                    TravelMode travelMode, String city) {
        try {
            // 使用同步锁控制请求频率
            synchronized (rateLimitLock) {
                long now = System.currentTimeMillis();
                long elapsed = now - lastRequestTime;
                if (elapsed < MIN_REQUEST_INTERVAL_MS) {
                    Thread.sleep(MIN_REQUEST_INTERVAL_MS - elapsed);
                }
                lastRequestTime = System.currentTimeMillis();
            }

            String origin = originLng + "," + originLat;
            String destination = destLng + "," + destLat;
            
            String url = buildDirectionUrl(origin, destination, travelMode, city);
            if (url == null) {
                return -1;
            }

            Log.d(TAG, "通勤时间计算: " + travelMode.getDisplayName() + ", " + origin + " -> " + destination);

            Request request = new Request.Builder()
                    .url(url)
                    .get()
                    .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    Log.w(TAG, "通勤时间计算失败: HTTP " + response.code());
                    return -1;
                }

                String responseBody = response.body().string();
                return parseDurationFromResponse(responseBody, travelMode);
            }
        } catch (Exception e) {
            Log.e(TAG, "通勤时间计算异常: " + e.getMessage(), e);
            return -1;
        }
    }

    /**
     * 构建路线规划URL
     */
    private String buildDirectionUrl(String origin, String destination, TravelMode travelMode, String city) {
        StringBuilder url = new StringBuilder(ApiConfig.AMAP_BASE_URL);
        
        switch (travelMode) {
            case DRIVING:
                url.append("/direction/driving?key=").append(ApiConfig.AMAP_WEB_API_KEY)
                   .append("&origin=").append(origin)
                   .append("&destination=").append(destination);
                break;
            case WALKING:
                url.append("/direction/walking?key=").append(ApiConfig.AMAP_WEB_API_KEY)
                   .append("&origin=").append(origin)
                   .append("&destination=").append(destination);
                break;
            case TRANSIT:
                url.append("/direction/transit/integrated?key=").append(ApiConfig.AMAP_WEB_API_KEY)
                   .append("&origin=").append(origin)
                   .append("&destination=").append(destination)
                   .append("&city=").append(city != null ? city : "北京")
                   .append("&strategy=0"); // 推荐路线
                break;
            default:
                return null;
        }
        
        return url.toString();
    }

    /**
     * 从路线规划响应中解析时长
     */
    private int parseDurationFromResponse(String responseBody, TravelMode travelMode) {
        try {
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            
            // 检查状态
            String status = jsonResponse.get("status").getAsString();
            if (!"1".equals(status)) {
                String info = jsonResponse.has("info") ? jsonResponse.get("info").getAsString() : "未知错误";
                Log.w(TAG, "路线规划API返回错误: " + info);
                return -1;
            }
            
            if (!jsonResponse.has("route")) {
                Log.w(TAG, "路线规划响应缺少route字段");
                return -1;
            }
            
            JsonObject route = jsonResponse.getAsJsonObject("route");
            int durationSeconds = -1;
            
            if (travelMode == TravelMode.TRANSIT) {
                // 公交路线
                JsonArray transits = route.getAsJsonArray("transits");
                if (transits != null && transits.size() > 0) {
                    JsonObject transit = transits.get(0).getAsJsonObject();
                    durationSeconds = transit.get("duration").getAsInt();
                }
            } else {
                // 驾车和步行路线
                JsonArray paths = route.getAsJsonArray("paths");
                if (paths != null && paths.size() > 0) {
                    JsonObject path = paths.get(0).getAsJsonObject();
                    durationSeconds = path.get("duration").getAsInt();
                }
            }
            
            if (durationSeconds > 0) {
                int durationMinutes = durationSeconds / 60;
                Log.d(TAG, "通勤时间: " + durationMinutes + "分钟 (" + travelMode.getDisplayName() + ")");
                return durationMinutes;
            }
        } catch (Exception e) {
            Log.e(TAG, "解析路线规划响应异常: " + e.getMessage(), e);
        }
        
        return -1;
    }

    /**
     * 批量计算景点列表中每个景点的通勤时间（从上一个景点出发）
     * @param attractions 景点列表
     * @param travelMode 出行方式
     * @param city 城市名称
     */
    public void calculateCommuteTimes(List<TravelPlan.Attraction> attractions, TravelMode travelMode, String city) {
        if (attractions == null || attractions.isEmpty()) {
            return;
        }
        
        // 第一个景点设置为起点，通勤时间为0
        attractions.get(0).setCommuteTime(0);
        
        // 计算每个景点到上一个景点的通勤时间
        for (int i = 1; i < attractions.size(); i++) {
            TravelPlan.Attraction prev = attractions.get(i - 1);
            TravelPlan.Attraction current = attractions.get(i);
            
            // 如果前一个景点没有有效坐标，跳过
            if (prev.getLatitude() == 0 && prev.getLongitude() == 0) {
                current.setCommuteTime(-1);
                continue;
            }
            
            // 如果当前景点没有有效坐标，跳过
            if (current.getLatitude() == 0 && current.getLongitude() == 0) {
                current.setCommuteTime(-1);
                continue;
            }
            
            int commuteTime = calculateCommuteTime(
                    prev.getLatitude(), prev.getLongitude(),
                    current.getLatitude(), current.getLongitude(),
                    travelMode, city
            );
            current.setCommuteTime(commuteTime);
        }
    }

    /**
     * 规划路线
     * @param attractions 景点列表
     * @return 路线数据
     */
    public RouteData planRoute(List<TravelPlan.Attraction> attractions) {
        if (attractions == null || attractions.size() < 2) {
            return getDefaultRouteData(attractions);
        }
        
        List<RouteData.RoutePath> paths = new ArrayList<>();
        
        try {
            RouteData.RoutePath walkingPath = planWalkingRoute(attractions);
            if (walkingPath != null) {
                paths.add(walkingPath);
            }
            
            RouteData.RoutePath transitPath = planTransitRoute(attractions);
            if (transitPath != null) {
                paths.add(transitPath);
            }
            
            RouteData.RoutePath drivingPath = planDrivingRoute(attractions);
            if (drivingPath != null) {
                paths.add(drivingPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        if (paths.isEmpty()) {
            return getDefaultRouteData(attractions);
        }
        
        return new RouteData(paths);
    }

    /**
     * 规划步行路线
     * @param attractions 景点列表
     * @return 步行路线
     */
    private RouteData.RoutePath planWalkingRoute(List<TravelPlan.Attraction> attractions) throws IOException {
        String origin = attractions.get(0).getLongitude() + "," + attractions.get(0).getLatitude();
        String destination = attractions.get(attractions.size() - 1).getLongitude() + "," + 
                            attractions.get(attractions.size() - 1).getLatitude();
        
        String url = ApiConfig.AMAP_BASE_URL + "/direction/walking?key=" + ApiConfig.AMAP_WEB_API_KEY +
                    "&origin=" + origin +
                    "&destination=" + destination;
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return null;
            }
            
            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            
            if (jsonResponse.has("route")) {
                JsonObject route = jsonResponse.getAsJsonObject("route");
                JsonArray paths = route.getAsJsonArray("paths");
                
                if (paths.size() > 0) {
                    JsonObject path = paths.get(0).getAsJsonObject();
                    double distance = path.get("distance").getAsDouble() / 1000;
                    int duration = path.get("duration").getAsInt() / 60;
                    
                    List<RouteData.LatLng> waypointsList = new ArrayList<>();
                    for (TravelPlan.Attraction attraction : attractions) {
                        waypointsList.add(new RouteData.LatLng(attraction.getLatitude(), attraction.getLongitude()));
                    }
                    
                    return new RouteData.RoutePath("步行", distance, duration, waypointsList);
                }
            }
        }
        
        return null;
    }

    /**
     * 规划公交路线
     * @param attractions 景点列表
     * @return 公交路线
     */
    private RouteData.RoutePath planTransitRoute(List<TravelPlan.Attraction> attractions) throws IOException {
        String origin = attractions.get(0).getLongitude() + "," + attractions.get(0).getLatitude();
        String destination = attractions.get(attractions.size() - 1).getLongitude() + "," + 
                            attractions.get(attractions.size() - 1).getLatitude();
        String city = "上海";
        
        String url = ApiConfig.AMAP_BASE_URL + "/direction/transit/integrated?key=" + ApiConfig.AMAP_WEB_API_KEY +
                    "&origin=" + origin +
                    "&destination=" + destination +
                    "&city=" + city +
                    "&strategy=0";
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return null;
            }
            
            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            
            if (jsonResponse.has("route")) {
                JsonObject route = jsonResponse.getAsJsonObject("route");
                JsonArray transits = route.getAsJsonArray("transits");
                
                if (transits.size() > 0) {
                    JsonObject transit = transits.get(0).getAsJsonObject();
                    double distance = transit.get("distance").getAsDouble() / 1000;
                    int duration = transit.get("duration").getAsInt() / 60;
                    
                    List<RouteData.LatLng> waypointsList = new ArrayList<>();
                    for (TravelPlan.Attraction attraction : attractions) {
                        waypointsList.add(new RouteData.LatLng(attraction.getLatitude(), attraction.getLongitude()));
                    }
                    
                    return new RouteData.RoutePath("公交", distance, duration, waypointsList);
                }
            }
        }
        
        return null;
    }

    /**
     * 规划驾车路线
     * @param attractions 景点列表
     * @return 驾车路线
     */
    private RouteData.RoutePath planDrivingRoute(List<TravelPlan.Attraction> attractions) throws IOException {
        String origin = attractions.get(0).getLongitude() + "," + attractions.get(0).getLatitude();
        String destination = attractions.get(attractions.size() - 1).getLongitude() + "," + 
                            attractions.get(attractions.size() - 1).getLatitude();
        
        StringBuilder waypoints = new StringBuilder();
        for (int i = 1; i < attractions.size() - 1; i++) {
            if (waypoints.length() > 0) {
                waypoints.append(";");
            }
            waypoints.append(attractions.get(i).getLongitude())
                    .append(",")
                    .append(attractions.get(i).getLatitude());
        }
        
        String url = ApiConfig.AMAP_BASE_URL + "/direction/driving?key=" + ApiConfig.AMAP_WEB_API_KEY +
                    "&origin=" + origin +
                    "&destination=" + destination;
        
        if (waypoints.length() > 0) {
            url += "&waypoints=" + waypoints.toString();
        }
        
        Request request = new Request.Builder()
                .url(url)
                .get()
                .build();
        
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                return null;
            }
            
            String responseBody = response.body().string();
            JsonObject jsonResponse = gson.fromJson(responseBody, JsonObject.class);
            
            if (jsonResponse.has("route")) {
                JsonObject route = jsonResponse.getAsJsonObject("route");
                JsonArray paths = route.getAsJsonArray("paths");
                
                if (paths.size() > 0) {
                    JsonObject path = paths.get(0).getAsJsonObject();
                    double distance = path.get("distance").getAsDouble() / 1000;
                    int duration = path.get("duration").getAsInt() / 60;
                    
                    List<RouteData.LatLng> waypointsList = new ArrayList<>();
                    for (TravelPlan.Attraction attraction : attractions) {
                        waypointsList.add(new RouteData.LatLng(attraction.getLatitude(), attraction.getLongitude()));
                    }
                    
                    return new RouteData.RoutePath("驾车", distance, duration, waypointsList);
                }
            }
        }
        
        return null;
    }

    /**
     * 获取默认路线数据
     * @param attractions 景点列表
     * @return 默认路线数据
     */
    private RouteData getDefaultRouteData(List<TravelPlan.Attraction> attractions) {
        List<RouteData.RoutePath> paths = new ArrayList<>();
        
        List<RouteData.LatLng> waypoints = new ArrayList<>();
        if (attractions != null) {
            for (TravelPlan.Attraction attraction : attractions) {
                waypoints.add(new RouteData.LatLng(attraction.getLatitude(), attraction.getLongitude()));
            }
        }
        
        paths.add(new RouteData.RoutePath("步行", 5.6, 120, waypoints));
        paths.add(new RouteData.RoutePath("公交", 6.2, 60, waypoints));
        paths.add(new RouteData.RoutePath("驾车", 7.8, 30, waypoints));
        
        return new RouteData(paths);
    }
}