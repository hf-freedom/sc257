package com.exam.controller;

import com.exam.common.Result;
import com.exam.entity.Exam;
import com.exam.entity.ExamSubmission;
import com.exam.entity.Question;
import com.exam.enums.SubmissionStatus;
import com.exam.storage.DataStorage;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/grading")
@CrossOrigin
public class GradingController {

    @GetMapping("/submissions/{examId}")
    public Result<List<ExamSubmission>> getExamSubmissions(@PathVariable String examId) {
        List<ExamSubmission> submissions = new ArrayList<>();
        for (ExamSubmission sub : DataStorage.SUBMISSIONS.values()) {
            if (examId.equals(sub.getExamId())) {
                submissions.add(sub);
            }
        }
        return Result.success(submissions);
    }

    @GetMapping("/review-needed")
    public Result<List<ExamSubmission>> getReviewNeededSubmissions() {
        List<ExamSubmission> submissions = new ArrayList<>();
        for (ExamSubmission sub : DataStorage.SUBMISSIONS.values()) {
            if (sub.getStatus() == SubmissionStatus.NEED_MANUAL_CHECK ||
                    sub.getStatus() == SubmissionStatus.PENDING_REVIEW) {
                submissions.add(sub);
            }
        }
        return Result.success(submissions);
    }

    @GetMapping("/submission-detail/{submissionId}")
    public Result<Map<String, Object>> getSubmissionDetail(@PathVariable String submissionId) {
        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(submission.getExamId());
        Exam exam = DataStorage.EXAMS.get(submission.getExamId());

        Map<String, Object> result = new HashMap<>();
        result.put("submission", submission);
        result.put("questions", questions);
        result.put("exam", exam);

        return Result.success(result);
    }

    @PostMapping("/grade-subjective")
    public Result<ExamSubmission> gradeSubjectiveQuestion(@RequestBody Map<String, Object> params) {
        String submissionId = (String) params.get("submissionId");
        String questionId = (String) params.get("questionId");
        Integer score = (Integer) params.get("score");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        List<Question> questions = DataStorage.EXAM_QUESTIONS.get(submission.getExamId());
        int currentSubjectiveScore = submission.getSubjectiveScore() != null ? submission.getSubjectiveScore() : 0;
        submission.setSubjectiveScore(currentSubjectiveScore + score);
        submission.setTotalScore(submission.getObjectiveScore() + submission.getSubjectiveScore());

        Exam exam = DataStorage.EXAMS.get(submission.getExamId());
        submission.setPassed(submission.getTotalScore() >= exam.getPassingScore());

        return Result.success(submission);
    }

    @PostMapping("/complete-grading")
    public Result<ExamSubmission> completeGrading(@RequestBody Map<String, String> params) {
        String submissionId = params.get("submissionId");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        submission.setStatus(SubmissionStatus.REVIEWED);

        return Result.success(submission);
    }

    @PostMapping("/approve")
    public Result<ExamSubmission> approveSubmission(@RequestBody Map<String, String> params) {
        String submissionId = params.get("submissionId");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        submission.setNeedsManualReview(false);
        submission.setStatus(SubmissionStatus.REVIEWED);

        return Result.success(submission);
    }

    @PostMapping("/reject")
    public Result<ExamSubmission> rejectSubmission(@RequestBody Map<String, String> params) {
        String submissionId = params.get("submissionId");

        ExamSubmission submission = DataStorage.SUBMISSIONS.get(submissionId);
        if (submission == null) {
            return Result.error("提交记录不存在");
        }

        submission.setNeedsManualReview(false);
        submission.setTotalScore(0);
        submission.setObjectiveScore(0);
        submission.setSubjectiveScore(0);
        submission.setPassed(false);
        submission.setStatus(SubmissionStatus.REVIEWED);

        return Result.success(submission);
    }

    @GetMapping("/statistics/{examId}")
    public Result<Map<String, Object>> getExamStatistics(@PathVariable String examId) {
        List<ExamSubmission> submissions = new ArrayList<>();
        for (ExamSubmission sub : DataStorage.SUBMISSIONS.values()) {
            if (examId.equals(sub.getExamId())) {
                submissions.add(sub);
            }
        }

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSubmissions", submissions.size());

        long passedCount = submissions.stream().filter(s -> s.getPassed() != null && s.getPassed()).count();
        stats.put("passedCount", passedCount);

        double avgScore = submissions.stream()
                .filter(s -> s.getTotalScore() != null)
                .mapToInt(ExamSubmission::getTotalScore)
                .average()
                .orElse(0.0);
        stats.put("avgScore", avgScore);

        long highRiskCount = submissions.stream().filter(s -> s.getRiskScore() >= 50).count();
        stats.put("highRiskCount", highRiskCount);

        return Result.success(stats);
    }
}
