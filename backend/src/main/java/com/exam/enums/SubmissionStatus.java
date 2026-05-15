package com.exam.enums;

public enum SubmissionStatus {
    IN_PROGRESS("in_progress", "答题中"),
    SUBMITTED("submitted", "已提交"),
    FORCE_SUBMITTED("force_submitted", "强制提交"),
    ABNORMAL_SUBMITTED("abnormal_submitted", "异常提交"),
    PENDING_REVIEW("pending_review", "待批改"),
    REVIEWED("reviewed", "已批改"),
    NEED_MANUAL_CHECK("need_manual_check", "需人工复核");

    private final String code;
    private final String desc;

    SubmissionStatus(String code, String desc) {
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
