package com.example.aitravelplanner.model;

import java.io.Serializable;

public class RouteItem implements Serializable {
    private static final long serialVersionUID = 1L;
    private int day;
    private String name;
    private String time;
    private double duration;
    private double latitude;
    private double longitude;
    private int commuteTime; // 通勤时间（分钟），-1表示未计算或不可达
    private String description; // 推荐理由/景点描述
    private int ticketPrice; // 门票价格（元），0表示免费

    public RouteItem(int day, String name, String time, double duration) {
        this.day = day;
        this.name = name;
        this.time = time;
        this.duration = duration;
        this.latitude = 0;
        this.longitude = 0;
        this.commuteTime = -1;
        this.description = "";
        this.ticketPrice = 0;
    }

    public RouteItem(int day, String name, String time, double duration, double latitude, double longitude) {
        this.day = day;
        this.name = name;
        this.time = time;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.commuteTime = -1;
        this.description = "";
        this.ticketPrice = 0;
    }

    public RouteItem(int day, String name, String time, double duration, double latitude, double longitude, int commuteTime) {
        this.day = day;
        this.name = name;
        this.time = time;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.commuteTime = commuteTime;
        this.description = "";
        this.ticketPrice = 0;
    }

    public RouteItem(int day, String name, String time, double duration, double latitude, double longitude, int commuteTime, String description) {
        this.day = day;
        this.name = name;
        this.time = time;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.commuteTime = commuteTime;
        this.description = description != null ? description : "";
        this.ticketPrice = 0;
    }

    public RouteItem(int day, String name, String time, double duration, double latitude, double longitude, int commuteTime, String description, int ticketPrice) {
        this.day = day;
        this.name = name;
        this.time = time;
        this.duration = duration;
        this.latitude = latitude;
        this.longitude = longitude;
        this.commuteTime = commuteTime;
        this.description = description != null ? description : "";
        this.ticketPrice = ticketPrice;
    }

    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public int getCommuteTime() {
        return commuteTime;
    }

    public void setCommuteTime(int commuteTime) {
        this.commuteTime = commuteTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getTicketPrice() {
        return ticketPrice;
    }

    public void setTicketPrice(int ticketPrice) {
        this.ticketPrice = ticketPrice;
    }

    /**
     * 获取格式化的门票价格
     * @return 格式化后的价格字符串
     */
    public String getFormattedTicketPrice() {
        if (ticketPrice <= 0) {
            return "免费";
        }
        return "¥" + ticketPrice;
    }

    /**
     * 获取格式化的通勤时间字符串
     * @return 格式化后的时间字符串
     */
    public String getFormattedCommuteTime() {
        if (commuteTime < 0) {
            return "";
        } else if (commuteTime == 0) {
            return "起点";
        } else if (commuteTime < 60) {
            return "约" + commuteTime + "分钟";
        } else {
            int hours = commuteTime / 60;
            int mins = commuteTime % 60;
            if (mins == 0) {
                return "约" + hours + "小时";
            }
            return "约" + hours + "小时" + mins + "分钟";
        }
    }

    public boolean hasValidLocation() {
        return latitude != 0 || longitude != 0;
    }
}
