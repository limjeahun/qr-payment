package qr.payment.config.thread;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class IoBoundThreadPoolConfig {
    private static final int corePoolSize = Runtime.getRuntime().availableProcessors();
    private static final int maxPoolSize = corePoolSize * 2;

    @Bean(name = "ioBoundExecutor", destroyMethod = "shutdown") // 1. destroyMethod로 자동 shutdown
    public ThreadPoolTaskExecutor ioBoundExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // 2. I/O-Bound 작업에 맞춰 고정된 스레드 풀 사용
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);

        executor.setQueueCapacity(50); // 대기 큐 설정
        executor.setThreadNamePrefix("io-thread-");

        // 3. CallerRunsPolicy 대신 AbortPolicy 사용 (기본값이므로 명시적으로 설정 안 해도 무방)
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());

        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(30);
        executor.initialize();
        return executor;
    }

}
