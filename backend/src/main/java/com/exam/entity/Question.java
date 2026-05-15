package com.exam.entity;

import com.exam.enums.DifficultyLevel;
import com.exam.enums.QuestionType;

import java.util.List;

public class Question {
    private String id;
    private String examId;
    private QuestionType type;
    private DifficultyLevel difficulty;
    private String content;
    private List<String> options;
    private String answer;
    private Integer score;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getExamId() { return examId; }
    public void setExamId(String examId) { this.examId = examId; }
    public QuestionType getType() { return type; }
    public void setType(QuestionType type) { this.type = type; }
    public DifficultyLevel getDifficulty() { return difficulty; }
    public void setDifficulty(DifficultyLevel difficulty) { this.difficulty = difficulty; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
