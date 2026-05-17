package com.inspection.enums;

public enum RectificationStatusEnum {
    PENDING("待整改"),
    SUBMITTED("已提交待复核"),
    REVIEW_PASSED("复核通过"),
    REVIEW_FAILED("复核失败"),
    OVERDUE("逾期未整改");

    private final String desc;

    RectificationStatusEnum(String desc) {
        this.desc = desc;
    }

    public String getDesc() { return desc; }
}
