package com.exam.enums;

public enum QuestionType {
    SINGLE_CHOICE("single_choice", "单选题"),
    MULTIPLE_CHOICE("multiple_choice", "多选题"),
    JUDGMENT("judgment", "判断题"),
    SHORT_ANSWER("short_answer", "简答题"),
    ESSAY("essay", "论述题");

    private final String code;
    private final String desc;

    QuestionType(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public boolean isObjective() {
        return this == SINGLE_CHOICE || this == MULTIPLE_CHOICE || this == JUDGMENT;
    }
}
