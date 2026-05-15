package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.Exam;
import com.exam.entity.Question;
import com.exam.enums.ExamStatus;
import com.exam.storage.DataStorage;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/exam")
@CrossOrigin
public class ExamController {

    @PostMapping("/create")
    public Result<Exam> createExam(@RequestBody Exam exam) {
        exam.setId(DataStorage.generateId());
        exam.setStatus(ExamStatus.DRAFT);
        exam.setCreateTime(new Date());
        exam.setUpdateTime(new Date());
        DataStorage.EXAMS.put(exam.getId(), exam);
        DataStorage.EXAM_QUESTIONS.put(exam.getId(), new ArrayList<>());
        return Result.success(exam);
    }

    @PutMapping("/update")
    public Result<Exam> updateExam(@RequestBody Exam exam) {
        Exam existing = DataStorage.EXAMS.get(exam.getId());
        if (existing == null) {
            return Result.error("考试不存在");
        }
        exam.setUpdateTime(new Date());
        DataStorage.EXAMS.put(exam.getId(), exam);
        return Result.success(exam);
    }

    @PutMapping("/publish/{examId}")
    public Result<Void> publishExam(@PathVariable String examId) {
        Exam exam = DataStorage.EXAMS.get(examId);
        if (exam == null) {
            return Result.error("考试不存在");
        }
        exam.setStatus(ExamStatus.PUBLISHED);
        exam.setUpdateTime(new Date());
        return Result.success();
    }

    @GetMapping("/teacher/{teacherId}")
    public Result<List<Exam>> getTeacherExams(@PathVariable String teacherId) {
        List<Exam> exams = new ArrayList<>();
        for (Exam exam : DataStorage.EXAMS.values()) {
            if (teacherId.equals(exam.getTeacherId())) {
                exams.add(exam);
            }
        }
        return Result.success(exams);
    }

    @GetMapping("/{examId}")
    public Result<Exam> getExam(@PathVariable String examId) {
        Exam exam = DataStorage.EXAMS.get(examId);
        if (exam == null) {
            return Result.error("考试不存在");
        }
        return Result.success(exam);
    }

    @GetMapping("/list")
    public Result<List<Exam>> listExams() {
        return Result.success(new ArrayList<>(DataStorage.EXAMS.values()));
    }

    @PostMapping("/question/add")
    public Result<Question> addQuestion(@RequestBody Question question) {
        question.setId(DataStorage.generateId());
        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(question.getExamId());
        if (questions == null) {
            questions = new ArrayList<>();
            DataStorage.EXAM_QUESTIONS.put(question.getExamId(), questions);
        }
        questions.add(question);
        return Result.success(question);
    }

    @PutMapping("/question/update")
    public Result<Question> updateQuestion(@RequestBody Question question) {
        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(question.getExamId());
        if (questions == null) {
            return Result.error("考试不存在");
        }
        for (int i = 0; i < questions.size(); i++) {
            if (questions.get(i).getId().equals(question.getId())) {
                questions.set(i, question);
                return Result.success(question);
            }
        }
        return Result.error("题目不存在");
    }

    @DeleteMapping("/question/{examId}/{questionId}")
    public Result<Void> deleteQuestion(@PathVariable String examId, @PathVariable String questionId) {
        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(examId);
        if (questions == null) {
            return Result.error("考试不存在");
        }
        questions.removeIf(q -> q.getId().equals(questionId));
        return Result.success();
    }

    @GetMapping("/questions/{examId}")
    public Result<List<Question>> getQuestions(@PathVariable String examId) {
        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(examId);
        if (questions == null) {
            questions = new ArrayList<>();
        }
        return Result.success(questions);
    }
}
