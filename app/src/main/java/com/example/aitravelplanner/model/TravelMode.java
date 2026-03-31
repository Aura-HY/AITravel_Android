package com.example.aitravelplanner.model;

/**
 * 出行方式枚举
 */
public enum TravelMode {
    DRIVING("driving", "驾车"),
    TRANSIT("transit", "公共交通"),
    WALKING("walking", "步行");

    private final String code;
    private final String displayName;

    TravelMode(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String getCode() {
        return code;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * 根据代码获取出行方式
     * @param code 代码（driving/transit/walking）
     * @return 对应的出行方式，默认返回 DRIVING
     */
    public static TravelMode fromCode(String code) {
        if (code == null) {
            return DRIVING;
        }
        switch (code.toLowerCase()) {
            case "driving":
                return DRIVING;
            case "transit":
                return TRANSIT;
            case "walking":
                return WALKING;
            default:
                return DRIVING;
        }
    }
}
