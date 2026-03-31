package com.example.aitravelplanner.model;

import java.util.List;

public class WeatherData {
    private String city;
    private List<DailyWeather> dailyWeathers;
    private CurrentWeather currentWeather;

    public WeatherData(String city, List<DailyWeather> dailyWeathers) {
        this.city = city;
        this.dailyWeathers = dailyWeathers;
    }

    public WeatherData(String city, CurrentWeather currentWeather) {
        this.city = city;
        this.currentWeather = currentWeather;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public List<DailyWeather> getDailyWeathers() {
        return dailyWeathers;
    }

    public void setDailyWeathers(List<DailyWeather> dailyWeathers) {
        this.dailyWeathers = dailyWeathers;
    }

    public CurrentWeather getCurrentWeather() {
        return currentWeather;
    }

    public void setCurrentWeather(CurrentWeather currentWeather) {
        this.currentWeather = currentWeather;
    }

    /**
     * 实时天气数据
     */
    public static class CurrentWeather {
        private String condition;       // 天气状况（如：晴、多云、小雨）
        private int temperature;        // 当前温度
        private int humidity;           // 湿度（百分比）
        private int windSpeed;          // 风速（km/h）
        private String windDirection;   // 风向
        private int feelsLike;          // 体感温度
        private int visibility;         // 能见度（km）
        private int pressure;           // 气压（hPa）
        private String updateTime;      // 更新时间

        public CurrentWeather() {}

        public CurrentWeather(String condition, int temperature, int humidity) {
            this.condition = condition;
            this.temperature = temperature;
            this.humidity = humidity;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }

        public int getTemperature() {
            return temperature;
        }

        public void setTemperature(int temperature) {
            this.temperature = temperature;
        }

        public int getHumidity() {
            return humidity;
        }

        public void setHumidity(int humidity) {
            this.humidity = humidity;
        }

        public int getWindSpeed() {
            return windSpeed;
        }

        public void setWindSpeed(int windSpeed) {
            this.windSpeed = windSpeed;
        }

        public String getWindDirection() {
            return windDirection;
        }

        public void setWindDirection(String windDirection) {
            this.windDirection = windDirection;
        }

        public int getFeelsLike() {
            return feelsLike;
        }

        public void setFeelsLike(int feelsLike) {
            this.feelsLike = feelsLike;
        }

        public int getVisibility() {
            return visibility;
        }

        public void setVisibility(int visibility) {
            this.visibility = visibility;
        }

        public int getPressure() {
            return pressure;
        }

        public void setPressure(int pressure) {
            this.pressure = pressure;
        }

        public String getUpdateTime() {
            return updateTime;
        }

        public void setUpdateTime(String updateTime) {
            this.updateTime = updateTime;
        }

        /**
         * 生成天气描述
         */
        public String toDescription() {
            StringBuilder sb = new StringBuilder();
            sb.append("当前天气：").append(condition);
            sb.append("，温度").append(temperature).append("℃");
            if (feelsLike != 0 && feelsLike != temperature) {
                sb.append("（体感").append(feelsLike).append("℃）");
            }
            if (humidity > 0) {
                sb.append("，湿度").append(humidity).append("%");
            }
            if (windSpeed > 0) {
                sb.append("，").append(windDirection != null ? windDirection : "")
                  .append("风").append(windSpeed).append("km/h");
            }
            return sb.toString();
        }
    }

    public static class DailyWeather {
        private String date;
        private int maxTemp;
        private int minTemp;
        private String condition;

        public DailyWeather(String date, int maxTemp, int minTemp, String condition) {
            this.date = date;
            this.maxTemp = maxTemp;
            this.minTemp = minTemp;
            this.condition = condition;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public int getMaxTemp() {
            return maxTemp;
        }

        public void setMaxTemp(int maxTemp) {
            this.maxTemp = maxTemp;
        }

        public int getMinTemp() {
            return minTemp;
        }

        public void setMinTemp(int minTemp) {
            this.minTemp = minTemp;
        }

        public String getCondition() {
            return condition;
        }

        public void setCondition(String condition) {
            this.condition = condition;
        }
    }
}