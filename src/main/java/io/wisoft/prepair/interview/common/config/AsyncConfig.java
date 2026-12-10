package io.wisoft.prepair.interview.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    // 질문 풀 생성 | 한 번에 하나만 실행, 실행 중이면 새 요청은 거절 (같은 생성이 겹쳐 비용이 두 배로 나가는 것 방지)
    @Bean
    public Executor questionPoolExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(0);
        executor.setThreadNamePrefix("question-pool");
        return executor;
    }

    // 화상 답변 분석 | 동시에 2개까지, 나머지는 대기열에서 차례로
    @Bean
    public Executor videoAnalysisExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("video-analysis");
        return executor;
    }
}
