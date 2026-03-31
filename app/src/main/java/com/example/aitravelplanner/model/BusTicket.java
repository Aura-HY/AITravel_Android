package com.example.aitravelplanner.model;

/**
 * 汽车票信息模型
 */
public class BusTicket {
    private String busId;            // 班次ID
    private String busNo;            // 班次号
    private String departStation;    // 出发车站
    private String arriveStation;    // 到达车站
    private String departCity;       // 出发城市
    private String arriveCity;       // 到达城市
    private String departTime;       // 出发时间（HH:mm）
    private String departDate;       // 出发日期（yyyy-MM-dd）
    private int duration;            // 历时（分钟）
    private double distance;         // 行程距离（公里）

    // 价格信息
    private double price;            // 票价
    private String currency;         // 货币单位

    // 座位信息
    private int totalSeats;          // 总座位数
    private int remainSeats;         // 剩余座位数
    private String seatType;         // 座位类型

    // 车辆信息
    private String busType;          // 车型（普通、豪华、卧铺等）
    private String busLicense;       // 车牌号

    // 其他信息
    private boolean canBook;         // 是否可预订
    private String remark;           // 备注

    // 默认构造函数
    public BusTicket() {}

    // Getters and Setters
    public String getBusId() { return busId; }
    public void setBusId(String busId) { this.busId = busId; }

    public String getBusNo() { return busNo; }
    public void setBusNo(String busNo) { this.busNo = busNo; }

    public String getDepartStation() { return departStation; }
    public void setDepartStation(String departStation) { this.departStation = departStation; }

    public String getArriveStation() { return arriveStation; }
    public void setArriveStation(String arriveStation) { this.arriveStation = arriveStation; }

    public String getDepartCity() { return departCity; }
    public void setDepartCity(String departCity) { this.departCity = departCity; }

    public String getArriveCity() { return arriveCity; }
    public void setArriveCity(String arriveCity) { this.arriveCity = arriveCity; }

    public String getDepartTime() { return departTime; }
    public void setDepartTime(String departTime) { this.departTime = departTime; }

    public String getDepartDate() { return departDate; }
    public void setDepartDate(String departDate) { this.departDate = departDate; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getRemainSeats() { return remainSeats; }
    public void setRemainSeats(int remainSeats) { this.remainSeats = remainSeats; }

    public String getSeatType() { return seatType; }
    public void setSeatType(String seatType) { this.seatType = seatType; }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public String getBusLicense() { return busLicense; }
    public void setBusLicense(String busLicense) { this.busLicense = busLicense; }

    public boolean isCanBook() { return canBook; }
    public void setCanBook(boolean canBook) { this.canBook = canBook; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    /**
     * 获取格式化的历时
     */
    public String getFormattedDuration() {
        if (duration <= 0) return "";
        int hours = duration / 60;
        int minutes = duration % 60;
        if (hours > 0 && minutes > 0) {
            return String.format("%d小时%d分", hours, minutes);
        } else if (hours > 0) {
            return String.format("%d小时", hours);
        } else {
            return String.format("%d分钟", minutes);
        }
    }

    /**
     * 获取格式化的价格
     */
    public String getFormattedPrice() {
        return price > 0 ? String.format("¥%.0f", price) : "暂无报价";
    }

    /**
     * 获取车型描述
     */
    public String getBusTypeText() {
        if (busType == null || busType.isEmpty()) return "普通";
        switch (busType.toLowerCase()) {
            case "luxury":
            case "豪华":
                return "豪华大巴";
            case "sleeper":
            case "卧铺":
                return "卧铺客车";
            case "express":
            case "快客":
                return "快客";
            default:
                return "普通班车";
        }
    }
}
