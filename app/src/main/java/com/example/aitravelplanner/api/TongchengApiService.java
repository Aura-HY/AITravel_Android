package com.example.aitravelplanner.api;

import android.util.Log;

import com.example.aitravelplanner.config.ApiConfig;
import com.example.aitravelplanner.model.BusTicket;
import com.example.aitravelplanner.model.FlightTicket;
import com.example.aitravelplanner.model.Hotel;
import com.example.aitravelplanner.model.TrainTicket;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * 同程旅行 API 服务类
 * 提供酒店预订、火车票、机票、汽车票查询服务
 *
 * API文档：https://open.ly.com/
 */
public class TongchengApiService {

    private static final String TAG = "TongchengApiService";
    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private OkHttpClient client;
    private Gson gson;

    public TongchengApiService() {
        client = new OkHttpClient.Builder()
                .connectTimeout(ApiConfig.TONGCHENG_CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(ApiConfig.TONGCHENG_READ_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(ApiConfig.TONGCHENG_CONNECT_TIMEOUT, TimeUnit.SECONDS)
                .build();
        gson = new Gson();
    }

    // ==================== 酒店服务 ====================

    /**
     * 搜索酒店
     * @param city 城市
     * @param keyword 关键词（可选）
     * @param checkIn 入住日期（yyyy-MM-dd）
     * @param checkOut 离店日期（yyyy-MM-dd）
     * @param pageIndex 页码
     * @param pageSize 每页数量
     * @return 酒店列表
     */
    public List<Hotel> searchHotels(String city, String keyword, String checkIn, String checkOut,
                                    int pageIndex, int pageSize) throws IOException {
        String endpoint = "/hotel/search";

        Map<String, String> params = new TreeMap<>();
        params.put("city", city);
        if (keyword != null && !keyword.isEmpty()) {
            params.put("keyword", keyword);
        }
        params.put("checkIn", checkIn);
        params.put("checkOut", checkOut);
        params.put("pageIndex", String.valueOf(pageIndex));
        params.put("pageSize", String.valueOf(pageSize));

        String response = callApi(endpoint, params);
        return parseHotelList(response);
    }

    /**
     * 获取酒店详情
     * @param hotelId 酒店ID
     * @param checkIn 入住日期
     * @param checkOut 离店日期
     * @return 酒店详情
     */
    public Hotel getHotelDetail(String hotelId, String checkIn, String checkOut) throws IOException {
        String endpoint = "/hotel/detail";

        Map<String, String> params = new TreeMap<>();
        params.put("hotelId", hotelId);
        params.put("checkIn", checkIn);
        params.put("checkOut", checkOut);

        String response = callApi(endpoint, params);
        return parseHotelDetail(response);
    }

    /**
     * 预订酒店
     * @param hotelId 酒店ID
     * @param roomId 房型ID
     * @param guestName 入住人姓名
     * @param guestPhone 入住人电话
     * @param checkIn 入住日期
     * @param checkOut 离店日期
     * @return 订单ID
     */
    public String bookHotel(String hotelId, String roomId, String guestName, String guestPhone,
                            String checkIn, String checkOut) throws IOException {
        String endpoint = "/hotel/book";

        Map<String, String> params = new TreeMap<>();
        params.put("hotelId", hotelId);
        params.put("roomId", roomId);
        params.put("guestName", guestName);
        params.put("guestPhone", guestPhone);
        params.put("checkIn", checkIn);
        params.put("checkOut", checkOut);

        String response = callApi(endpoint, params);
        return parseOrderId(response);
    }

    // ==================== 火车票服务 ====================

    /**
     * 查询火车票
     * @param departCity 出发城市
     * @param arriveCity 到达城市
     * @param date 出发日期（yyyy-MM-dd）
     * @return 车次列表
     */
    public List<TrainTicket> searchTrainTickets(String departCity, String arriveCity, String date) throws IOException {
        String endpoint = "/train/search";

        Map<String, String> params = new TreeMap<>();
        params.put("departCity", departCity);
        params.put("arriveCity", arriveCity);
        params.put("date", date);

        String response = callApi(endpoint, params);
        return parseTrainTicketList(response);
    }

    /**
     * 查询高铁票
     * @param departCity 出发城市
     * @param arriveCity 到达城市
     * @param date 出发日期
     * @return 高铁车次列表
     */
    public List<TrainTicket> searchHighSpeedTrains(String departCity, String arriveCity, String date) throws IOException {
        List<TrainTicket> allTickets = searchTrainTickets(departCity, arriveCity, date);
        List<TrainTicket> highSpeedTrains = new ArrayList<>();
        for (TrainTicket ticket : allTickets) {
            if ("G".equals(ticket.getTrainType()) || "D".equals(ticket.getTrainType()) || "C".equals(ticket.getTrainType())) {
                highSpeedTrains.add(ticket);
            }
        }
        return highSpeedTrains;
    }

    /**
     * 预订火车票
     * @param trainNo 车次号
     * @param departDate 出发日期
     * @param seatType 座位类型
     * @param passengerName 乘客姓名
     * @param passengerId 乘客身份证号
     * @param passengerPhone 乘客手机号
     * @return 订单ID
     */
    public String bookTrainTicket(String trainNo, String departDate, String seatType,
                                  String passengerName, String passengerId, String passengerPhone) throws IOException {
        String endpoint = "/train/book";

        Map<String, String> params = new TreeMap<>();
        params.put("trainNo", trainNo);
        params.put("departDate", departDate);
        params.put("seatType", seatType);
        params.put("passengerName", passengerName);
        params.put("passengerId", passengerId);
        params.put("passengerPhone", passengerPhone);

        String response = callApi(endpoint, params);
        return parseOrderId(response);
    }

    // ==================== 机票服务 ====================

    /**
     * 查询机票
     * @param departCity 出发城市
     * @param arriveCity 到达城市
     * @param date 出发日期（yyyy-MM-dd）
     * @return 航班列表
     */
    public List<FlightTicket> searchFlights(String departCity, String arriveCity, String date) throws IOException {
        String endpoint = "/flight/search";

        Map<String, String> params = new TreeMap<>();
        params.put("departCity", departCity);
        params.put("arriveCity", arriveCity);
        params.put("date", date);

        String response = callApi(endpoint, params);
        return parseFlightTicketList(response);
    }

    /**
     * 预订机票
     * @param flightNo 航班号
     * @param departDate 出发日期
     * @param cabinClass 舱位等级
     * @param passengerName 乘客姓名
     * @param passengerId 乘客身份证号
     * @param passengerPhone 乘客手机号
     * @return 订单ID
     */
    public String bookFlight(String flightNo, String departDate, String cabinClass,
                             String passengerName, String passengerId, String passengerPhone) throws IOException {
        String endpoint = "/flight/book";

        Map<String, String> params = new TreeMap<>();
        params.put("flightNo", flightNo);
        params.put("departDate", departDate);
        params.put("cabinClass", cabinClass);
        params.put("passengerName", passengerName);
        params.put("passengerId", passengerId);
        params.put("passengerPhone", passengerPhone);

        String response = callApi(endpoint, params);
        return parseOrderId(response);
    }

    // ==================== 汽车票服务 ====================

    /**
     * 查询汽车票
     * @param departCity 出发城市
     * @param arriveCity 到达城市
     * @param date 出发日期（yyyy-MM-dd）
     * @return 班次列表
     */
    public List<BusTicket> searchBusTickets(String departCity, String arriveCity, String date) throws IOException {
        String endpoint = "/bus/search";

        Map<String, String> params = new TreeMap<>();
        params.put("departCity", departCity);
        params.put("arriveCity", arriveCity);
        params.put("date", date);

        String response = callApi(endpoint, params);
        return parseBusTicketList(response);
    }

    /**
     * 预订汽车票
     * @param busId 班次ID
     * @param departDate 出发日期
     * @param passengerName 乘客姓名
     * @param passengerId 乘客身份证号
     * @param passengerPhone 乘客手机号
     * @return 订单ID
     */
    public String bookBusTicket(String busId, String departDate,
                                String passengerName, String passengerId, String passengerPhone) throws IOException {
        String endpoint = "/bus/book";

        Map<String, String> params = new TreeMap<>();
        params.put("busId", busId);
        params.put("departDate", departDate);
        params.put("passengerName", passengerName);
        params.put("passengerId", passengerId);
        params.put("passengerPhone", passengerPhone);

        String response = callApi(endpoint, params);
        return parseOrderId(response);
    }

    // ==================== API调用核心方法 ====================

    /**
     * 调用同程API
     * @param endpoint 接口路径
     * @param params 请求参数
     * @return 响应内容
     */
    private String callApi(String endpoint, Map<String, String> params) throws IOException {
        // 添加公共参数
        String timestamp = new SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(new Date());
        params.put("appId", ApiConfig.TONGCHENG_APP_ID);
        params.put("timestamp", timestamp);
        params.put("format", "json");
        params.put("version", "1.0");

        // 生成签名
        String sign = generateSignature(params);
        params.put("sign", sign);

        // 构建请求URL
        String url = ApiConfig.TONGCHENG_BASE_URL + endpoint;

        // 构建请求体
        JsonObject requestBody = new JsonObject();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            requestBody.addProperty(entry.getKey(), entry.getValue());
        }

        Log.d(TAG, "请求URL: " + url);
        Log.d(TAG, "请求参数: " + requestBody.toString());

        Request request = new Request.Builder()
                .url(url)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .post(RequestBody.create(requestBody.toString(), JSON))
                .build();

        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                Log.e(TAG, "API请求失败: " + response.code() + " - " + errorBody);
                throw new IOException("API request failed with code " + response.code() + ": " + errorBody);
            }

            String responseBody = response.body() != null ? response.body().string() : "";
            Log.d(TAG, "响应内容: " + responseBody);
            return responseBody;
        }
    }

    /**
     * 生成API签名
     * 签名规则：将所有参数按key排序，拼接成key=value&格式，最后加上appSecret，进行MD5加密
     * @param params 请求参数
     * @return 签名字符串
     */
    private String generateSignature(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();

        // 按key排序拼接参数（使用TreeMap已排序）
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().isEmpty()) {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }

        // 添加appSecret
        sb.append("appSecret=").append(ApiConfig.TONGCHENG_APP_SECRET);

        // MD5加密
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(sb.toString().getBytes("UTF-8"));
            StringBuilder hexString = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString().toUpperCase();
        } catch (Exception e) {
            Log.e(TAG, "签名生成失败: " + e.getMessage());
            throw new RuntimeException("签名生成失败", e);
        }
    }

    // ==================== 响应解析方法 ====================

    private List<Hotel> parseHotelList(String response) {
        List<Hotel> hotels = new ArrayList<>();
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data") && json.get("data").isJsonArray()) {
                JsonArray dataArray = json.getAsJsonArray("data");
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonObject hotelJson = dataArray.get(i).getAsJsonObject();
                    Hotel hotel = gson.fromJson(hotelJson, Hotel.class);
                    hotels.add(hotel);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "解析酒店列表失败: " + e.getMessage());
        }
        return hotels;
    }

    private Hotel parseHotelDetail(String response) {
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data")) {
                return gson.fromJson(json.get("data"), Hotel.class);
            }
        } catch (Exception e) {
            Log.e(TAG, "解析酒店详情失败: " + e.getMessage());
        }
        return null;
    }

    private List<TrainTicket> parseTrainTicketList(String response) {
        List<TrainTicket> tickets = new ArrayList<>();
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data") && json.get("data").isJsonArray()) {
                JsonArray dataArray = json.getAsJsonArray("data");
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonObject ticketJson = dataArray.get(i).getAsJsonObject();
                    TrainTicket ticket = gson.fromJson(ticketJson, TrainTicket.class);
                    tickets.add(ticket);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "解析火车票列表失败: " + e.getMessage());
        }
        return tickets;
    }

    private List<FlightTicket> parseFlightTicketList(String response) {
        List<FlightTicket> tickets = new ArrayList<>();
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data") && json.get("data").isJsonArray()) {
                JsonArray dataArray = json.getAsJsonArray("data");
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonObject ticketJson = dataArray.get(i).getAsJsonObject();
                    FlightTicket ticket = gson.fromJson(ticketJson, FlightTicket.class);
                    tickets.add(ticket);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "解析机票列表失败: " + e.getMessage());
        }
        return tickets;
    }

    private List<BusTicket> parseBusTicketList(String response) {
        List<BusTicket> tickets = new ArrayList<>();
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data") && json.get("data").isJsonArray()) {
                JsonArray dataArray = json.getAsJsonArray("data");
                for (int i = 0; i < dataArray.size(); i++) {
                    JsonObject ticketJson = dataArray.get(i).getAsJsonObject();
                    BusTicket ticket = gson.fromJson(ticketJson, BusTicket.class);
                    tickets.add(ticket);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "解析汽车票列表失败: " + e.getMessage());
        }
        return tickets;
    }

    private String parseOrderId(String response) {
        try {
            JsonObject json = JsonParser.parseString(response).getAsJsonObject();
            if (json.has("data")) {
                JsonObject data = json.getAsJsonObject("data");
                if (data.has("orderId")) {
                    return data.get("orderId").getAsString();
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "解析订单ID失败: " + e.getMessage());
        }
        return null;
    }
}
