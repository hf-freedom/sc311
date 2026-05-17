package com.inspection.enums;

public enum SeverityEnum {
    LOW("低", 24, 1),
    MEDIUM("中", 72, 3),
    HIGH("高", 168, 5),
    CRITICAL("严重", 168, 10);

    private final String desc;
    private final int deadlineHours;
    private final int scoreDeduction;

    SeverityEnum(String desc, int deadlineHours, int scoreDeduction) {
        this.desc = desc;
        this.deadlineHours = deadlineHours;
        this.scoreDeduction = scoreDeduction;
    }

    public String getDesc() { return desc; }
    public int getDeadlineHours() { return deadlineHours; }
    public int getScoreDeduction() { return scoreDeduction; }
}
