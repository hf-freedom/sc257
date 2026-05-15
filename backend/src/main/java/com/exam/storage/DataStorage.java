package com.exam.storage;

import com.exam.entity.*;
import com.exam.enums.DifficultyLevel;
import com.exam.enums.ExamStatus;
import com.exam.enums.QuestionType;
import com.exam.enums.SubmissionStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStorage {
    public static final Map<String, User> USERS = new ConcurrentHashMap<>();
    public static final Map<String, Exam> EXAMS = new ConcurrentHashMap<>();
    public static final Map<String, List<Question>> EXAM_QUESTIONS = new ConcurrentHashMap<>();
    public static final Map<String, ExamSubmission> SUBMISSIONS = new ConcurrentHashMap<>();
    public static final Map<String, List<ExamSubmission>> STUDENT_SUBMISSIONS = new ConcurrentHashMap<>();

    static {
        initUsers();
        initSampleData();
    }

    private static void initUsers() {
        User teacher = new User();
        teacher.setId("t1");
        teacher.setUsername("teacher1");
        teacher.setName("张老师");
        teacher.setRole("teacher");
        teacher.setPassword("123456");
        USERS.put("t1", teacher);

        User student1 = new User();
        student1.setId("s1");
        student1.setUsername("student1");
        student1.setName("学生甲");
        student1.setRole("student");
        student1.setPassword("123456");
        USERS.put("s1", student1);

        User student2 = new User();
        student2.setId("s2");
        student2.setUsername("student2");
        student2.setName("学生乙");
        student2.setRole("student");
        student2.setPassword("123456");
        USERS.put("s2", student2);
    }

    private static void initSampleData() {
        Exam exam = new Exam();
        exam.setId("exam001");
        exam.setTeacherId("t1");
        exam.setName("Java基础期中考试");
        exam.setDescription("测试学生Java基础知识掌握情况");
        exam.setStatus(ExamStatus.PUBLISHED);
        exam.setDuration(60);
        exam.setMaxAttempts(2);
        exam.setMaxScreenSwitches(3);
        exam.setRiskThreshold(50.0);
        exam.setPassingScore(60);
        Map<String, Integer> ratio = new HashMap<>();
        ratio.put("easy", 50);
        ratio.put("medium", 30);
        ratio.put("hard", 20);
        exam.setDifficultyRatio(ratio);
        exam.setTotalScore(100);
        exam.setStartTime(new Date());
        exam.setEndTime(new Date(System.currentTimeMillis() + 7 * 24 * 60 * 60 * 1000L));
        exam.setCreateTime(new Date());
        EXAMS.put("exam001", exam);

        List<Question> questions = new ArrayList<>();

        Question q1 = new Question();
        q1.setId("q1");
        q1.setExamId("exam001");
        q1.setType(QuestionType.SINGLE_CHOICE);
        q1.setDifficulty(DifficultyLevel.EASY);
        q1.setContent("Java中定义类的关键字是？");
        q1.setOptions(Arrays.asList("class", "interface", "enum", "struct"));
        q1.setAnswer("A");
        q1.setScore(5);
        questions.add(q1);

        Question q2 = new Question();
        q2.setId("q2");
        q2.setExamId("exam001");
        q2.setType(QuestionType.SINGLE_CHOICE);
        q2.setDifficulty(DifficultyLevel.EASY);
        q2.setContent("Java的基本数据类型不包括？");
        q2.setOptions(Arrays.asList("int", "String", "boolean", "double"));
        q2.setAnswer("B");
        q2.setScore(5);
        questions.add(q2);

        Question q3 = new Question();
        q3.setId("q3");
        q3.setExamId("exam001");
        q3.setType(QuestionType.SINGLE_CHOICE);
        q3.setDifficulty(DifficultyLevel.MEDIUM);
        q3.setContent("以下哪个是Java的正确注释方式？");
        q3.setOptions(Arrays.asList("/* 注释 */", "<!-- 注释 -->", "# 注释", "' 注释"));
        q3.setAnswer("A");
        q3.setScore(10);
        questions.add(q3);

        Question q4 = new Question();
        q4.setId("q4");
        q4.setExamId("exam001");
        q4.setType(QuestionType.JUDGMENT);
        q4.setDifficulty(DifficultyLevel.EASY);
        q4.setContent("Java是一种面向对象的编程语言。");
        q4.setAnswer("true");
        q4.setScore(5);
        questions.add(q4);

        Question q5 = new Question();
        q5.setId("q5");
        q5.setExamId("exam001");
        q5.setType(QuestionType.MULTIPLE_CHOICE);
        q5.setDifficulty(DifficultyLevel.MEDIUM);
        q5.setContent("以下哪些是Java的访问修饰符？");
        q5.setOptions(Arrays.asList("public", "private", "protected", "internal"));
        q5.setAnswer("A,B,C");
        q5.setScore(10);
        questions.add(q5);

        Question q6 = new Question();
        q6.setId("q6");
        q6.setExamId("exam001");
        q6.setType(QuestionType.SINGLE_CHOICE);
        q6.setDifficulty(DifficultyLevel.HARD);
        q6.setContent("Java中HashMap的底层实现是？");
        q6.setOptions(Arrays.asList("数组+链表", "红黑树", "数组+链表+红黑树", "链表"));
        q6.setAnswer("C");
        q6.setScore(10);
        questions.add(q6);

        Question q7 = new Question();
        q7.setId("q7");
        q7.setExamId("exam001");
        q7.setType(QuestionType.SHORT_ANSWER);
        q7.setDifficulty(DifficultyLevel.MEDIUM);
        q7.setContent("简述Java中==和equals()的区别。");
        q7.setScore(15);
        questions.add(q7);

        Question q8 = new Question();
        q8.setId("q8");
        q8.setExamId("exam001");
        q8.setType(QuestionType.ESSAY);
        q8.setDifficulty(DifficultyLevel.HARD);
        q8.setContent("详细描述Java的异常处理机制，并说明try-catch-finally的执行流程。");
        q8.setScore(40);
        questions.add(q8);

        EXAM_QUESTIONS.put("exam001", questions);
    }

    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }
}
