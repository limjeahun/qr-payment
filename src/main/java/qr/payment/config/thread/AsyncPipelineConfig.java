package qr.payment.config.thread;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import qr.payment.common.pipeline.TypedThreadAsyncPipeline;

@Configuration
public class AsyncPipelineConfig {

    @Bean
    public AsyncPipelineFactory asyncpipelineFactory(@Qualifier("threadPoolTaskExecutor") ThreadPoolTaskExecutor executor) {
        return new AsyncPipelineFactory(executor);
    }

    public static class AsyncPipelineFactory {
        private final ThreadPoolTaskExecutor executor;

        public AsyncPipelineFactory(ThreadPoolTaskExecutor executor) {
            this.executor = executor;
        }

        public <T> TypedThreadAsyncPipeline<T> create(Class<T> type) {
            return new TypedThreadAsyncPipeline<>(executor);
        }
    }

}
