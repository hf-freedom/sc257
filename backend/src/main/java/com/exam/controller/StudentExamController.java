package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.Exam;
import com.exam.entity.ExamSubmission;
import com.exam.entity.Question;
import com.exam.entity.User;
import com.exam.enums.DifficultyLevel;
import com.exam.enums.QuestionType;
import com.exam.enums.SubmissionStatus;
import com.exam.storage.DataStorage;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student/exam")
@CrossOrigin
public class StudentExamController {

    @GetMapping("/available/{studentId}")
    public Result<List<Exam>> getAvailableExams(@PathVariable String studentId) {
        List<Exam> availableExams = new ArrayList<>();
        Date now = new Date();
        for (Exam exam : DataStorage.EXAMS.values()) {
            if (exam.getStatus().getCode().equals("published") &&
                    exam.getStartTime().before(now) &&
                    exam.getEndTime().after(now)) {
                availableExams.add(exam);
            }
        }
        return Result.success(availableExams);
    }

    @PostMapping("/start")
    public Result<Map<String, Object>> startExam(@RequestBody Map<String, String> params) {
        String examId = params.get("examId");
        String studentId = params.get("studentId");

        Exam exam = DataStorage.EXAMS.get(examId);
        if (exam == null) {
            return Result.error("考试不存在");
        }

        List<ExamSubmission> studentSubmissions = DataStorage.STUDENT_SUBMISSIONS
                .computeIfAbsent(studentId + "_" + examId, k -> new ArrayList<>());

        if (studentSubmissions.size() >= exam.getMaxAttempts()) {
            return Result.error("已达到最大考试次数");
        }

        for (ExamSubmission sub : studentSubmissions) {
            if (sub.getStatus() == SubmissionStatus.IN_PROGRESS) {
                return Result.error("您有正在进行的考试，请先完成或提交");
            }
        }

        ExamSubmission submission = new ExamSubmission();
        submission.setId(DataStorage.generateId());
        submission.setExamId(examId);
        submission.setStudentId(studentId);
        User student = DataStorage.USERS.get(studentId);
        submission.setStudentName(student != null ? student.getName() : "未知");
        submission.setAttemptNumber(studentSubmissions.size() + 1);
        submission.setStartTime(new Date());
        submission.setEndTime(new Date(System.currentTimeMillis() + exam.getDuration() * 60 * 1000L));
        submission.setRemainingTime(exam.getDuration() * 60);
        submission.setScreenSwitchCount(0);
        submission.setTimeoutCount(0);
        submission.setAbnormalSubmitCount(0);
        submission.setRiskScore(0.0);
        submission.setStatus(SubmissionStatus.IN_PROGRESS);
        submission.setAnswers(new HashMap<>());

        studentSubmissions.add(submission);
        DataStorage.SUBMISSIONS.put(submission.getId(), submission);

        List<Question> allQuestions = DataStorage.EXAM_QUESTIONS.get(examId);
        List<Question> shuffledQuestions = selectQuestionsByDifficulty(allQuestions, exam.getDifficultyRatio());

        Map<String, Object> result = new HashMap<>();
        result.put("submissionId", submission.getId());
        result.put("exam", exam);
        result.put("questions", shuffledQuestions);
        result.put("endTime", submission.getEndTime());

        return Result.success(result);
    }

    private List<Question> selectQuestionsByDifficulty(List<Question> allQuestions, Map<String, Integer> ratio) {
        if (allQuestions == null || allQuestions.isEmpty()) {
            return new ArrayList<>();
        }
        if (ratio == null || ratio.isEmpty()) {
            List<Question> shuffled = new ArrayList<>(allQuestions);
            Collections.shuffle(shuffled);
            return shuffled;
        }

        Map<DifficultyLevel, List<Question>> grouped = allQuestions.stream()
                .collect(Collectors.groupingBy(Question::getDifficulty));

        List<Question> result = new ArrayList<>();
        int totalQuestions = allQuestions.size();

        for (Map.Entry<String, Integer> entry : ratio.entrySet()) {
            DifficultyLevel level = DifficultyLevel.valueOf(entry.getKey().toUpperCase());
            List<Question> levelQuestions = grouped.getOrDefault(level, new ArrayList<>());
            int count = (int) Math.ceil(totalQuestions * entry.getValue() / 100.0);
            count = Math.min(count, levelQuestions.size());

            Collections.shuffle(levelQuestions);
            result.addAll(levelQuestions.subList(0, count));
        }

        Collections.shuffle(result);
        return result;
    }

    @PostMapping("/answer")
    public Result<Void> saveAnswer(@RequestBody Map<String, Object> params) {
        String submissionId = (String) params.get("submissionId");
        String questionId = (String) params.get("questionId");
        String answer = (String) params.get("answer");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        submission.getAnswers().put(questionId, answer);
        return Result.success();
    }

    @PostMapping("/recordScreenSwitch")
    public Result<Map<String, Object>> recordScreenSwitch(@RequestBody Map<String, String> params) {
        String submissionId = params.get("submissionId");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        submission.setScreenSwitchCount(submission.getScreenSwitchCount() + 1);

        Exam exam = DataStorage.EXAMS.get(submission.getExamId());
        boolean exceeded = submission.getScreenSwitchCount() > exam.getMaxScreenSwitches();

        double riskIncrement = exceeded ? 10 : 5;
        submission.setRiskScore(submission.getRiskScore() + riskIncrement);

        Map<String, Object> result = new HashMap<>();
        result.put("screenSwitchCount", submission.getScreenSwitchCount());
        result.put("riskScore", submission.getRiskScore());
        result.put("exceeded", exceeded);

        return Result.success(result);
    }

    @PostMapping("/submit")
    public Result<ExamSubmission> submitExam(@RequestBody Map<String, Object> params) {
        String submissionId = (String) params.get("submissionId");
        boolean isAbnormal = Boolean.parseBoolean(params.getOrDefault("isAbnormal", "false").toString());
        boolean isTimeout = Boolean.parseBoolean(params.getOrDefault("isTimeout", "false").toString());

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        @SuppressWarnings("unchecked")
        Map<String, String> answers = (Map<String, String>) params.get("answers");
        if (answers != null) {
            submission.setAnswers(answers);
        }

        submission.setSubmitTime(new Date());
        
        if (isTimeout) {
            submission.setStatus(SubmissionStatus.FORCE_SUBMITTED);
            submission.setTimeoutCount(submission.getTimeoutCount() + 1);
            submission.setRiskScore(submission.getRiskScore() + 15);
        } else if (isAbnormal) {
            submission.setStatus(SubmissionStatus.ABNORMAL_SUBMITTED);
            submission.setAbnormalSubmitCount(submission.getAbnormalSubmitCount() + 1);
            submission.setRiskScore(submission.getRiskScore() + 20);
        } else {
            submission.setStatus(SubmissionStatus.SUBMITTED);
        }

        gradeObjectiveQuestions(submission);
        checkManualReview(submission);
        calculateMakeUpEligibility(submission);

        return Result.success(submission);
    }

    private void gradeObjectiveQuestions(ExamSubmission submission) {
        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(submission.getExamId());
        int objectiveScore = 0;

        for (Question question : questions) {
            if (question.getType().isObjective()) {
                String studentAnswer = submission.getAnswers().get(question.getId());
                String correctAnswer = question.getAnswer();

                if (studentAnswer != null && studentAnswer.equalsIgnoreCase(correctAnswer)) {
                    objectiveScore += question.getScore();
                }
            }
        }

        submission.setObjectiveScore(objectiveScore);
        submission.setSubjectiveScore(0);
        submission.setTotalScore(objectiveScore);
    }

    private void checkManualReview(ExamSubmission submission) {
        Exam exam = DataStorage.EXAMS.get(submission.getExamId());
        boolean needsReview = submission.getRiskScore() >= exam.getRiskThreshold();

        submission.setNeedsManualReview(needsReview);

        if (needsReview) {
            submission.setStatus(SubmissionStatus.NEED_MANUAL_CHECK);
        } else {
            submission.setStatus(SubmissionStatus.PENDING_REVIEW);
            submission.setPassed(submission.getTotalScore() >= exam.getPassingScore());
        }
    }

    private void calculateMakeUpEligibility(ExamSubmission submission) {
        Exam exam = DataStorage.EXAMS.get(submission.getExamId());

        boolean hasMoreAttempts = submission.getAttemptNumber() < exam.getMaxAttempts();
        boolean notPassed = submission.getPassed() == null || !submission.getPassed();
        boolean lowRisk = submission.getRiskScore() < exam.getRiskThreshold() * 0.8;

        submission.setMakeUpEligible(hasMoreAttempts && notPassed && lowRisk);
    }

    @GetMapping("/submissions/{studentId}")
    public Result<List<ExamSubmission>> getStudentSubmissions(@PathVariable String studentId) {
        List<ExamSubmission> allSubmissions = new ArrayList<>();
        for (ExamSubmission submission : DataStorage.SUBMISSIONS.values()) {
            if (studentId.equals(submission.getStudentId())) {
                allSubmissions.add(submission);
            }
        }
        return Result.success(allSubmissions);
    }

    @GetMapping("/submission/{submissionId}")
    public Result<ExamSubmission> getSubmission(@PathVariable String submissionId) {
        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }
        return Result.success(submission);
    }
}
