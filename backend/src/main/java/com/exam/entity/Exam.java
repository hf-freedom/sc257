package com.exam.entity;

import com.exam.enums.ExamStatus;

import java.util.Date;
import java.util.Map;

public class Exam {
    private String id;
    private String teacherId;
    private String name;
    private String description;
    private ExamStatus status;
    private Date startTime;
    private Date endTime;
    private Integer duration;
    private Integer maxAttempts;
    private Integer maxScreenSwitches;
    private Double riskThreshold;
    private Integer passingScore;
    private Map<String, Integer> difficultyRatio;
    private Integer totalScore;
    private Date createTime;
    private Date updateTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public ExamStatus getStatus() { return status; }
    public void setStatus(ExamStatus status) { this.status = status; }
    public Date getStartTime() { return startTime; }
    public void setStartTime(Date startTime) { this.startTime = startTime; }
    public Date getEndTime() { return endTime; }
    public void setEndTime(Date endTime) { this.endTime = endTime; }
    public Integer getDuration() { return duration; }
    public void setDuration(Integer duration) { this.duration = duration; }
    public Integer getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(Integer maxAttempts) { this.maxAttempts = maxAttempts; }
    public Integer getMaxScreenSwitches() { return maxScreenSwitches; }
    public void setMaxScreenSwitches(Integer maxScreenSwitches) { this.maxScreenSwitches = maxScreenSwitches; }
    public Double getRiskThreshold() { return riskThreshold; }
    public void setRiskThreshold(Double riskThreshold) { this.riskThreshold = riskThreshold; }
    public Integer getPassingScore() { return passingScore; }
    public void setPassingScore(Integer passingScore) { this.passingScore = passingScore; }
    public Map<String, Integer> getDifficultyRatio() { return difficultyRatio; }
    public void setDifficultyRatio(Map<String, Integer> difficultyRatio) { this.difficultyRatio = difficultyRatio; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public Date getCreateTime() { return createTime; }
    public void setCreateTime(Date createTime) { this.createTime = createTime; }
    public Date getUpdateTime() { return updateTime; }
    public void setUpdateTime(Date updateTime) { this.updateTime = updateTime; }
}
