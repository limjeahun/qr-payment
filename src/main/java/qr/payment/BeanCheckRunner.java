package qr.payment;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BeanCheckRunner implements ApplicationRunner {
    private final RedisTemplate<String, Object> redisTemplate;
    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("==========================================================");
        log.info("Checking injected RedisTemplate configuration...");
        log.info(">> Injected RedisTemplate Bean Class: {}", redisTemplate.getClass().getName());
        log.info(">> ValueSerializer Class: {}", redisTemplate.getValueSerializer().getClass().getName());
        log.info(">> HashValueSerializer Class: {}", redisTemplate.getHashValueSerializer().getClass().getName());
        log.info("==========================================================");
    }
}
