package com.example.aitravelplanner.model;

/**
 * 机票信息模型
 */
public class FlightTicket {
    private String flightNo;         // 航班号（如 MU1234）
    private String airline;          // 航空公司
    private String airlineCode;      // 航空公司代码
    private String aircraftType;     // 机型
    private String departAirport;    // 出发机场
    private String arriveAirport;    // 到达机场
    private String departAirportCode; // 出发机场代码
    private String arriveAirportCode; // 到达机场代码
    private String departCity;       // 出发城市
    private String arriveCity;       // 到达城市
    private String departTime;       // 出发时间（HH:mm）
    private String arriveTime;       // 到达时间（HH:mm）
    private String departDate;       // 出发日期（yyyy-MM-dd）
    private String arriveDate;       // 到达日期（跨天时不同）
    private int duration;            // 飞行时长（分钟）
    private double distance;         // 飞行距离（公里）

    // 价格信息
    private double economyPrice;     // 经济舱价格
    private double businessPrice;    // 商务舱价格
    private double firstClassPrice;  // 头等舱价格

    // 余票信息
    private int economyLeft;         // 经济舱余票
    private int businessLeft;        // 商务舱余票
    private int firstClassLeft;      // 头等舱余票

    // 其他信息
    private String meal;             // 餐食
    private boolean isStop;          // 是否经停
    private String stopCity;         // 经停城市
    private boolean isShare;         // 是否共享航班
    private String shareFlightNo;    // 共享航班号
    private boolean canBook;         // 是否可预订
    private double discount;         // 折扣
    private String cabinClass;       // 推荐舱位
    private String remark;           // 备注

    // 默认构造函数
    public FlightTicket() {}

    // Getters and Setters
    public String getFlightNo() { return flightNo; }
    public void setFlightNo(String flightNo) { this.flightNo = flightNo; }

    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }

    public String getAirlineCode() { return airlineCode; }
    public void setAirlineCode(String airlineCode) { this.airlineCode = airlineCode; }

    public String getAircraftType() { return aircraftType; }
    public void setAircraftType(String aircraftType) { this.aircraftType = aircraftType; }

    public String getDepartAirport() { return departAirport; }
    public void setDepartAirport(String departAirport) { this.departAirport = departAirport; }

    public String getArriveAirport() { return arriveAirport; }
    public void setArriveAirport(String arriveAirport) { this.arriveAirport = arriveAirport; }

    public String getDepartAirportCode() { return departAirportCode; }
    public void setDepartAirportCode(String departAirportCode) { this.departAirportCode = departAirportCode; }

    public String getArriveAirportCode() { return arriveAirportCode; }
    public void setArriveAirportCode(String arriveAirportCode) { this.arriveAirportCode = arriveAirportCode; }

    public String getDepartCity() { return departCity; }
    public void setDepartCity(String departCity) { this.departCity = departCity; }

    public String getArriveCity() { return arriveCity; }
    public void setArriveCity(String arriveCity) { this.arriveCity = arriveCity; }

    public String getDepartTime() { return departTime; }
    public void setDepartTime(String departTime) { this.departTime = departTime; }

    public String getArriveTime() { return arriveTime; }
    public void setArriveTime(String arriveTime) { this.arriveTime = arriveTime; }

    public String getDepartDate() { return departDate; }
    public void setDepartDate(String departDate) { this.departDate = departDate; }

    public String getArriveDate() { return arriveDate; }
    public void setArriveDate(String arriveDate) { this.arriveDate = arriveDate; }

    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    public double getEconomyPrice() { return economyPrice; }
    public void setEconomyPrice(double economyPrice) { this.economyPrice = economyPrice; }

    public double getBusinessPrice() { return businessPrice; }
    public void setBusinessPrice(double businessPrice) { this.businessPrice = businessPrice; }

    public double getFirstClassPrice() { return firstClassPrice; }
    public void setFirstClassPrice(double firstClassPrice) { this.firstClassPrice = firstClassPrice; }

    public int getEconomyLeft() { return economyLeft; }
    public void setEconomyLeft(int economyLeft) { this.economyLeft = economyLeft; }

    public int getBusinessLeft() { return businessLeft; }
    public void setBusinessLeft(int businessLeft) { this.businessLeft = businessLeft; }

    public int getFirstClassLeft() { return firstClassLeft; }
    public void setFirstClassLeft(int firstClassLeft) { this.firstClassLeft = firstClassLeft; }

    public String getMeal() { return meal; }
    public void setMeal(String meal) { this.meal = meal; }

    public boolean isStop() { return isStop; }
    public void setStop(boolean stop) { isStop = stop; }

    public String getStopCity() { return stopCity; }
    public void setStopCity(String stopCity) { this.stopCity = stopCity; }

    public boolean isShare() { return isShare; }
    public void setShare(boolean share) { isShare = share; }

    public String getShareFlightNo() { return shareFlightNo; }
    public void setShareFlightNo(String shareFlightNo) { this.shareFlightNo = shareFlightNo; }

    public boolean isCanBook() { return canBook; }
    public void setCanBook(boolean canBook) { this.canBook = canBook; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public String getCabinClass() { return cabinClass; }
    public void setCabinClass(String cabinClass) { this.cabinClass = cabinClass; }

    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }

    /**
     * 获取格式化的飞行时长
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
        if (economyPrice > 0) minPrice = Math.min(minPrice, economyPrice);
        if (businessPrice > 0) minPrice = Math.min(minPrice, businessPrice);
        if (firstClassPrice > 0) minPrice = Math.min(minPrice, firstClassPrice);
        return minPrice == Double.MAX_VALUE ? 0 : minPrice;
    }

    /**
     * 获取格式化的最低价格
     */
    public String getFormattedMinPrice() {
        double minPrice = getMinPrice();
        return minPrice > 0 ? String.format("¥%.0f起", minPrice) : "暂无报价";
    }

    /**
     * 获取折扣描述
     */
    public String getDiscountText() {
        if (discount <= 0 || discount >= 10) return "";
        return String.format("%.1f折", discount);
    }
}
