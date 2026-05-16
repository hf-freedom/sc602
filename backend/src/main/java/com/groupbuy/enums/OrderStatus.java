package com.groupbuy.enums;

public enum OrderStatus {
    PENDING_PAYMENT("待支付"),
    PAID("已支付"),
    GROUP_FORMED("已成团"),
    WAITING_DELIVERY("待配送"),
    DELIVERING("配送中"),
    WAITING_PICKUP("待提货"),
    VERIFIED("已核销"),
    REFUNDING("退款中"),
    REFUNDED("已退款"),
    CANCELLED("已取消");

    private String desc;

    OrderStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}