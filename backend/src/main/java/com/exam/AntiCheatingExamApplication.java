package com.exam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AntiCheatingExamApplication {
    public static void main(String[] args) {
        SpringApplication.run(AntiCheatingExamApplication.class, args);
        System.out.println("=========================================");
        System.out.println("  在线考试防作弊系统后端启动成功！");
        System.out.println("  后端地址: http://localhost:8002");
        System.out.println("=========================================");
    }
}
