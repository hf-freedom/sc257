package com.exam.entity;

import com.exam.enums.SubmissionStatus;

import java.util.Date;
import java.util.Map;

public class ExamSubmission {
    private String id;
    private String examId;
    private String studentId;
    private String studentName;
    private Integer attemptNumber;
    private Map<String, String> answers;
    private Date startTime;
    private Date endTime;
    private Date submitTime;
    private Integer remainingTime;
    private Integer screenSwitchCount;
    private Integer timeoutCount;
    private Integer abnormalSubmitCount;
    private Double riskScore;
    private SubmissionStatus status;
    private Integer objectiveScore;
    private Integer subjectiveScore;
    private Integer totalScore;
    private Boolean passed;
    private Boolean needsManualReview;
    private Boolean makeUpEligible;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getExamId() { return examId; }
    public void setExamId(String examId) { this.examId = examId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Integer getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(Integer attemptNumber) { this.attemptNumber = attemptNumber; }
    public Map<String, String> getAnswers() { return answers; }
    public void setAnswers(Map<String, String> answers) { this.answers = answers; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
    public Date getSubmitTime() { return submitTime; }
    public void setSubmitTime(Date submitTime) { this.submitTime = submitTime; }
    public Integer getRemainingTime() { return remainingTime; }
    public void setRemainingTime(Integer remainingTime) { this.remainingTime = remainingTime; }
    public Integer getScreenSwitchCount() { return screenSwitchCount; }
    public void setScreenSwitchCount(Integer screenSwitchCount) { this.screenSwitchCount = screenSwitchCount; }
    public Integer getTimeoutCount() { return timeoutCount; }
    public void setTimeoutCount(Integer timeoutCount) { this.timeoutCount = timeoutCount; }
    public Integer getAbnormalSubmitCount() { return abnormalSubmitCount; }
    public void setAbnormalSubmitCount(Integer abnormalSubmitCount) { this.abnormalSubmitCount = abnormalSubmitCount; }
    public Double getRiskScore() { return riskScore; }
    public void setRiskScore(Double riskScore) { this.riskScore = riskScore; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public Integer getObjectiveScore() { return objectiveScore; }
    public void setObjectiveScore(Integer objectiveScore) { this.objectiveScore = objectiveScore; }
    public Integer getSubjectiveScore() { return subjectiveScore; }
    public void setSubjectiveScore(Integer subjectiveScore) { this.subjectiveScore = subjectiveScore; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public Boolean getPassed() { return passed; }
    public void setPassed(Boolean passed) { this.passed = passed; }
    public Boolean getNeedsManualReview() { return needsManualReview; }
    public void setNeedsManualReview(Boolean needsManualReview) { this.needsManualReview = needsManualReview; }
    public Boolean getMakeUpEligible() { return makeUpEligible; }
    public void setMakeUpEligible(Boolean makeUpEligible) { this.makeUpEligible = makeUpEligible; }
}
