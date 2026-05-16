package com.groupbuy.enums;

public enum ActivityStatus {
    PENDING("待开始"),
    ONGOING("进行中"),
    GROUP_FORMED("已成团"),
    FAILED("成团失败"),
    FINISHED("已结束");

    private String desc;

    ActivityStatus(String desc) {
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }
}