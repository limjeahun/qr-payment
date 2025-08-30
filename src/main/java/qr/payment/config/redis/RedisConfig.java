package qr.payment.config.redis;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import qr.payment.infrastructure.events.subscriber.RedisMessageSubscriber;

@EnableRedisRepositories(
        basePackages = "qr.payment.infrastructure.persistence.repository.read",
        redisTemplateRef = "lz4RedisTemplate"
)
@Configuration
public class RedisConfig {
    @Value("${spring.data.redis.host}")
    private String host;

    @Value("${spring.data.redis.port}")
    private int port;

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        return new LettuceConnectionFactory(host, port);
    }

    @Bean
    public RedisSerializer<Object> redisValueSerializer() {
        return new Lz4RedisSerializer();
    }

    @Bean(name = "lz4RedisTemplate")
    @Primary
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory,
                                                       RedisSerializer<Object> valueSerializer) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(connectionFactory);
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        // Value 직렬화/역직렬화에 Lz4Serializer 를 사용
        redisTemplate.setValueSerializer(valueSerializer);
        redisTemplate.setHashValueSerializer(valueSerializer);
        return redisTemplate;
    }

    @Bean
    MessageListenerAdapter messageListenerAdapter(RedisMessageSubscriber subscriber,
                                                  RedisSerializer<Object> valueSerializer) {
        MessageListenerAdapter adapter = new MessageListenerAdapter(subscriber, "handleMessage");
        // 어댑터가 메시지를 받으면, 이 Serializer 를 사용해 자동으로 역직렬화(압축 해제 포함)하도록 설정
        adapter.setSerializer(valueSerializer);
        adapter.afterPropertiesSet(); // 설정 적용
        return adapter;
    }

    @Bean
    RedisMessageListenerContainer redisContainer(RedisConnectionFactory connectionFactory,
                                                 MessageListenerAdapter listenerAdapter) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(listenerAdapter, new ChannelTopic("common-events"));
        return container;
    }

}
