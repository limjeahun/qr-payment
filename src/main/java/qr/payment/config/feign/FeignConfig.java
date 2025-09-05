package qr.payment.config.feign;

import feign.Logger;
import feign.codec.ErrorDecoder;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import qr.payment.application.log.port.out.ApiLogRepository;

@EnableFeignClients(basePackages = "qr.payment.infrastructure.external")
@Configuration
@RequiredArgsConstructor
public class FeignConfig {

    private final ApiLogRepository apiLogRepository;

    @Bean
    public Logger feignLogger() {
        return new FeignLogger(apiLogRepository);
    }

    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    @Bean
    public ErrorDecoder errorDecoder() {
        return new FeignErrorDecoder();
    }

}
