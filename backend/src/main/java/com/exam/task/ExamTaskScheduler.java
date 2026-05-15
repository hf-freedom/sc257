package com.exam.task;

import com.exam.entity.Exam;
import com.exam.entity.ExamSubmission;
import com.exam.enums.SubmissionStatus;
import com.exam.storage.DataStorage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class ExamTaskScheduler {

    @Scheduled(fixedRate = 60000)
    public void forceSubmitTimeoutExams() {
        Date now = new Date();

        for (ExamSubmission submission : DataStorage.SUBMISSIONS.values()) {
            if (submission.getStatus() == SubmissionStatus.IN_PROGRESS) {
                if (submission.getEndTime() != null && now.after(submission.getEndTime())) {
                    submission.setSubmitTime(now);
                    submission.setStatus(SubmissionStatus.FORCE_SUBMITTED);
                    submission.setTimeoutCount(submission.getTimeoutCount() + 1);
                    submission.setRiskScore(submission.getRiskScore() + 15);

                    gradeObjectiveQuestions(submission);
                    checkManualReview(submission);
                    calculateMakeUpEligibility(submission);
                }
            }
        }
    }

    private void gradeObjectiveQuestions(ExamSubmission submission) {
        var questions = DataStorage.EXAM_QUESTIONS.get(submission.getExamId());
        if (questions == null) return;

        int objectiveScore = 0;
        for (var question : questions) {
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
        if (exam == null) return;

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
        if (exam == null) return;

        boolean hasMoreAttempts = submission.getAttemptNumber() < exam.getMaxAttempts();
        boolean notPassed = submission.getPassed() == null || !submission.getPassed();
        boolean lowRisk = submission.getRiskScore() < exam.getRiskThreshold() * 0.8;

        submission.setMakeUpEligible(hasMoreAttempts && notPassed && lowRisk);
    }
}
