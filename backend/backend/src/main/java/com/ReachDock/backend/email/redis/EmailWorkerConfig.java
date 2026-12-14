package com.ReachDock.backend.email.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class EmailWorkerConfig {

    @Bean("emailWorkerExecutor")
    public ThreadPoolTaskExecutor emailWorkerExecutor(
            @Value("${app.email.worker.concurrency:5}")
            int concurrency
    ) {

        ThreadPoolTaskExecutor executor =
                new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(concurrency);
        executor.setMaxPoolSize(concurrency);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("email-worker-");
        executor.initialize();

        return executor;
    }
}