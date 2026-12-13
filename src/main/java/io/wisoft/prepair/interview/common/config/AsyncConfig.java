package io.wisoft.prepair.interview.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    // 질문 풀 생성 | 한 번에 하나만 실행, 실행 중이면 새 요청을 거절해 중복 생성 비용 방지
    @Bean
    public Executor questionPoolExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("question-pool");
        return executor;
    }

    // 화상 답변 리뷰 | 동시에 2개까지 실행, 나머지는 대기열에서 차례로 처리
    @Bean
    public Executor answerReviewExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("answer-review");
        return executor;
    }

    // 화상 리포트 생성 | 리포트 생성이 길어도 답변 리뷰가 밀리지 않게 풀 분리
    @Bean
    public Executor sessionReportExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("session-report");
        return executor;
    }
}
