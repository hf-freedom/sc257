package com.exam.enums;

public enum ExamStatus {
    DRAFT("draft", "草稿"),
    PUBLISHED("published", "已发布"),
    IN_PROGRESS("in_progress", "进行中"),
    FINISHED("finished", "已结束");

    private final String code;
    private final String desc;

    ExamStatus(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
