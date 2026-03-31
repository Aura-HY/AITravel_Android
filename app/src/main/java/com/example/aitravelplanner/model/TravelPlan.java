package com.example.aitravelplanner.model;

import java.util.List;

public class TravelPlan {
    private String destination;
    private int days;
    private List<DayPlan> dayPlans;
    private WeatherData weatherData;
    // 当地活动推荐
    private String localActivities;
    // 风土人情介绍
    private String localCulture;
    // 天气预报摘要
    private String weatherSummary;
    // 完整的每日行程文本
    private String dailyScheduleText;
    // 完整的天气信息文本
    private String weatherDetailText;
    // 用户预算（元）
    private int budget;
    // 预估总花费（元）
    private int estimatedTotalCost;
    // 每日花费估算
    private String dailyCostEstimate;

    public TravelPlan(String destination, int days, List<DayPlan> dayPlans, WeatherData weatherData) {
        this.destination = destination;
        this.days = days;
        this.dayPlans = dayPlans;
        this.weatherData = weatherData;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public List<DayPlan> getDayPlans() {
        return dayPlans;
    }

    public void setDayPlans(List<DayPlan> dayPlans) {
        this.dayPlans = dayPlans;
    }

    public WeatherData getWeatherData() {
        return weatherData;
    }

    public void setWeatherData(WeatherData weatherData) {
        this.weatherData = weatherData;
    }

    public String getLocalActivities() {
        return localActivities;
    }

    public void setLocalActivities(String localActivities) {
        this.localActivities = localActivities;
    }

    public String getLocalCulture() {
        return localCulture;
    }

    public void setLocalCulture(String localCulture) {
        this.localCulture = localCulture;
    }

    public String getWeatherSummary() {
        return weatherSummary;
    }

    public void setWeatherSummary(String weatherSummary) {
        this.weatherSummary = weatherSummary;
    }

    public String getDailyScheduleText() {
        return dailyScheduleText;
    }

    public void setDailyScheduleText(String dailyScheduleText) {
        this.dailyScheduleText = dailyScheduleText;
    }

    public String getWeatherDetailText() {
        return weatherDetailText;
    }

    public void setWeatherDetailText(String weatherDetailText) {
        this.weatherDetailText = weatherDetailText;
    }

    public int getBudget() {
        return budget;
    }

    public void setBudget(int budget) {
        this.budget = budget;
    }

    public int getEstimatedTotalCost() {
        return estimatedTotalCost;
    }

    public void setEstimatedTotalCost(int estimatedTotalCost) {
        this.estimatedTotalCost = estimatedTotalCost;
    }

    public String getDailyCostEstimate() {
        return dailyCostEstimate;
    }

    public void setDailyCostEstimate(String dailyCostEstimate) {
        this.dailyCostEstimate = dailyCostEstimate;
    }

    /**
     * 计算总门票费用
     */
    public int calculateTotalTicketCost() {
        int total = 0;
        for (DayPlan dayPlan : dayPlans) {
            for (Attraction attraction : dayPlan.getAttractions()) {
                total += attraction.getTicketPrice();
            }
        }
        return total;
    }

    public List<Attraction> getAttractions() {
        List<Attraction> attractions = new java.util.ArrayList<>();
        for (DayPlan dayPlan : dayPlans) {
            attractions.addAll(dayPlan.getAttractions());
        }
        return attractions;
    }

    public static class DayPlan {
        private int day;
        private List<Attraction> attractions;

        public DayPlan(int day, List<Attraction> attractions) {
            this.day = day;
            this.attractions = attractions;
        }

        public int getDay() {
            return day;
        }

        public void setDay(int day) {
            this.day = day;
        }

        public List<Attraction> getAttractions() {
            return attractions;
        }

        public void setAttractions(List<Attraction> attractions) {
            this.attractions = attractions;
        }
    }

    public static class Attraction {
        private String name;
        private String description;
        private double latitude;
        private double longitude;
        private int commuteTime; // 通勤时间（分钟），-1表示未计算或不可达
        private int ticketPrice; // 门票价格（元），0表示免费

        public Attraction(String name, String description, double latitude, double longitude) {
            this.name = name;
            this.description = description;
            this.latitude = latitude;
            this.longitude = longitude;
            this.commuteTime = -1; // 默认值
            this.ticketPrice = 0; // 默认免费
        }

        public Attraction(String name, String description, double latitude, double longitude, int commuteTime) {
            this.name = name;
            this.description = description;
            this.latitude = latitude;
            this.longitude = longitude;
            this.commuteTime = commuteTime;
            this.ticketPrice = 0;
        }

        public Attraction(String name, String description, double latitude, double longitude, int commuteTime, int ticketPrice) {
            this.name = name;
            this.description = description;
            this.latitude = latitude;
            this.longitude = longitude;
            this.commuteTime = commuteTime;
            this.ticketPrice = ticketPrice;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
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
         * @return 格式化后的时间字符串，如"约30分钟"
         */
        public String getFormattedCommuteTime() {
            if (commuteTime < 0) {
                return "未知";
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
    }
}