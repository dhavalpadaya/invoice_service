package com.example.invoiceprocessing.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class EnrichmentExecutorConfig {

    @Value("${enrichment.executor.corePoolSize}")
    private int corePoolSize;

    @Value("${enrichment.executor.maxPoolSize}")
    private int maxPoolSize;

    @Value("${enrichment.executor.queueCapacity}")
    private int queueCapacity;

    @Bean(name = "enrichmentExecutor")
    public Executor enrichmentExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setThreadNamePrefix("Enrichment-");
        executor.initialize();
        return executor;
    }
}