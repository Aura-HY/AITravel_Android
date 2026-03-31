package com.example.aitravelplanner.model;

/**
 * 酒店信息模型
 */
public class Hotel {
    private String hotelId;          // 酒店ID
    private String hotelName;        // 酒店名称
    private String hotelNameEn;      // 酒店英文名
    private String address;          // 酒店地址
    private String city;             // 所在城市
    private String district;         // 所在区县
    private double latitude;         // 纬度
    private double longitude;        // 经度
    private double rating;           // 评分
    private int starRating;          // 星级（1-5）
    private double minPrice;         // 最低价格
    private double maxPrice;         // 最高价格
    private String currency;         // 货币单位
    private String mainImage;        // 主图URL
    private String[] images;         // 图片列表
    private String[] facilities;     // 设施列表
    private String description;      // 酒店描述
    private String phone;            // 联系电话
    private int reviewCount;         // 评论数
    private double distance;         // 距离市中心距离(km)

    // 默认构造函数
    public Hotel() {}

    // Getters and Setters
    public String getHotelId() { return hotelId; }
    public void setHotelId(String hotelId) { this.hotelId = hotelId; }

    public String getHotelName() { return hotelName; }
    public void setHotelName(String hotelName) { this.hotelName = hotelName; }

    public String getHotelNameEn() { return hotelNameEn; }
    public void setHotelNameEn(String hotelNameEn) { this.hotelNameEn = hotelNameEn; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getStarRating() { return starRating; }
    public void setStarRating(int starRating) { this.starRating = starRating; }

    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = minPrice; }

    public double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(double maxPrice) { this.maxPrice = maxPrice; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getMainImage() { return mainImage; }
    public void setMainImage(String mainImage) { this.mainImage = mainImage; }

    public String[] getImages() { return images; }
    public void setImages(String[] images) { this.images = images; }

    public String[] getFacilities() { return facilities; }
    public void setFacilities(String[] facilities) { this.facilities = facilities; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }

    public double getDistance() { return distance; }
    public void setDistance(double distance) { this.distance = distance; }

    /**
     * 获取格式化的价格范围
     */
    public String getFormattedPriceRange() {
        if (minPrice <= 0) return "暂无报价";
        if (maxPrice > minPrice) {
            return String.format("¥%.0f - ¥%.0f", minPrice, maxPrice);
        }
        return String.format("¥%.0f起", minPrice);
    }

    /**
     * 获取星级描述
     */
    public String getStarRatingText() {
        if (starRating <= 0) return "未评级";
        if (starRating >= 5) return "五星级";
        if (starRating >= 4) return "四星级";
        if (starRating >= 3) return "三星级";
        return "经济型";
    }
}
