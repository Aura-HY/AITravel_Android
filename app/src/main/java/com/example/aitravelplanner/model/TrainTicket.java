package com.example.aitravelplanner.model;

/**
 * 火车票信息模型
 * 适用于高铁、动车、普通火车
 */
public class TrainTicket {
    private String trainNo;          // 车次号（如 G1234）
    private String trainType;        // 车次类型（G-高铁, D-动车, T-特快, K-快速, Z-直达）
    private String departStation;    // 出发站
    private String arriveStation;    // 到达站
    private String departStationCode; // 出发站代码
    private String arriveStationCode; // 到达站代码
    private String departTime;       // 出发时间（HH:mm）
    private String arriveTime;       // 到达时间（HH:mm）
    private String departDate;       // 出发日期（yyyy-MM-dd）
    private int duration;            // 历时（分钟）
    private double distance;         // 行程距离（公里）

    // 座位价格信息
    private double businessClassPrice;    // 商务座价格
    private double firstClassPrice;       // 一等座价格
    private double secondClassPrice;      // 二等座价格
    private double softSleeperPrice;      // 软卧价格
    private double hardSleeperPrice;      // 硬卧价格
    private double softSeatPrice;         // 软座价格
    private double hardSeatPrice;         // 硬座价格

    // 座位余票信息
    private int businessClassLeft;    // 商务座余票
    private int firstClassLeft;       // 一等座余票
    private int secondClassLeft;      // 二等座余票
    private int softSleeperLeft;      // 软卧余票
    private int hardSleeperLeft;      // 硬卧余票
    private int softSeatLeft;         // 软座余票
    private int hardSeatLeft;         // 硬座余票

    private boolean canBook;          // 是否可预订
    private String remark;            // 备注

    // 默认构造函数
    public TrainTicket() {}

    // Getters and Setters
    public String getTrainNo() { return trainNo; }
    public void setTrainNo(String trainNo) { this.trainNo = trainNo; }

    public String getTrainType() { return trainType; }
    public void setTrainType(String trainType) { this.trainType = trainType; }

    public String getDepartStation() { return departStation; }
    public void setDepartStation(String departStation) { this.departStation = departStation; }

    public String getArriveStation() { return arriveStation; }
    public void setArriveStation(String arriveStation) { this.arriveStation = arriveStation; }

    public String getDepartStationCode() { return departStationCode; }
    public void setDepartStationCode(String departStationCode) { this.departStationCode = departStationCode; }

    public String getArriveStationCode() { return arriveStationCode; }
    public void setArriveStationCode(String arriveStationCode) { this.arriveStationCode = arriveStationCode; }

    public String getDepartTime() { return departTime; }
    public void setDepartTime(String departTime) { this.departTime = departTime; }

    public String getArriveTime() { return arriveTime; }
    public void setArriveTime(String arriveTime) { this.arriveTime = arriveTime; }

    public String getDepartDate() { return departDate; }
    public void setDepartDate(String departDate) { this.departDate = departDate; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public double getBusinessClassPrice() { return businessClassPrice; }
    public void setBusinessClassPrice(double businessClassPrice) { this.businessClassPrice = businessClassPrice; }

    public double getFirstClassPrice() { return firstClassPrice; }
    public void setFirstClassPrice(double firstClassPrice) { this.firstClassPrice = firstClassPrice; }

    public double getSecondClassPrice() { return secondClassPrice; }
    public void setSecondClassPrice(double secondClassPrice) { this.secondClassPrice = secondClassPrice; }

    public double getSoftSleeperPrice() { return softSleeperPrice; }
    public void setSoftSleeperPrice(double softSleeperPrice) { this.softSleeperPrice = softSleeperPrice; }

    public double getHardSleeperPrice() { return hardSleeperPrice; }
    public void setHardSleeperPrice(double hardSleeperPrice) { this.hardSleeperPrice = hardSleeperPrice; }

    public double getSoftSeatPrice() { return softSeatPrice; }
    public void setSoftSeatPrice(double softSeatPrice) { this.softSeatPrice = softSeatPrice; }

    public double getHardSeatPrice() { return hardSeatPrice; }
    public void setHardSeatPrice(double hardSeatPrice) { this.hardSeatPrice = hardSeatPrice; }

    public int getBusinessClassLeft() { return businessClassLeft; }
    public void setBusinessClassLeft(int businessClassLeft) { this.businessClassLeft = businessClassLeft; }

    public int getFirstClassLeft() { return firstClassLeft; }
    public void setFirstClassLeft(int firstClassLeft) { this.firstClassLeft = firstClassLeft; }

    public int getSecondClassLeft() { return secondClassLeft; }
    public void setSecondClassLeft(int secondClassLeft) { this.secondClassLeft = secondClassLeft; }

    public int getSoftSleeperLeft() { return softSleeperLeft; }
    public void setSoftSleeperLeft(int softSleeperLeft) { this.softSleeperLeft = softSleeperLeft; }

    public int getHardSleeperLeft() { return hardSleeperLeft; }
    public void setHardSleeperLeft(int hardSleeperLeft) { this.hardSleeperLeft = hardSleeperLeft; }

    public int getSoftSeatLeft() { return softSeatLeft; }
    public void setSoftSeatLeft(int softSeatLeft) { this.softSeatLeft = softSeatLeft; }

    public int getHardSeatLeft() { return hardSeatLeft; }
    public void setHardSeatLeft(int hardSeatLeft) { this.hardSeatLeft = hardSeatLeft; }

    public boolean isCanBook() { return canBook; }
    public void setCanBook(boolean canBook) { this.canBook = canBook; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    /**
     * 获取车次类型名称
     */
    public String getTrainTypeName() {
        if (trainType == null || trainType.isEmpty()) return "火车";
        switch (trainType) {
            case "G": return "高铁";
            case "D": return "动车";
            case "C": return "城际";
            case "Z": return "直达";
            case "T": return "特快";
            case "K": return "快速";
            default: return "火车";
        }
    }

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
     * 获取最低价格
     */
    public double getMinPrice() {
        double minPrice = Double.MAX_VALUE;
        if (hardSeatPrice > 0) minPrice = Math.min(minPrice, hardSeatPrice);
        if (softSeatPrice > 0) minPrice = Math.min(minPrice, softSeatPrice);
        if (hardSleeperPrice > 0) minPrice = Math.min(minPrice, hardSleeperPrice);
        if (softSleeperPrice > 0) minPrice = Math.min(minPrice, softSleeperPrice);
        if (secondClassPrice > 0) minPrice = Math.min(minPrice, secondClassPrice);
        if (firstClassPrice > 0) minPrice = Math.min(minPrice, firstClassPrice);
        if (businessClassPrice > 0) minPrice = Math.min(minPrice, businessClassPrice);
        return minPrice == Double.MAX_VALUE ? 0 : minPrice;
    }

    /**
     * 获取格式化的最低价格
     */
    public String getFormattedMinPrice() {
        double minPrice = getMinPrice();
        return minPrice > 0 ? String.format("¥%.0f起", minPrice) : "暂无报价";
    }
}
