package qr.payment.infrastructure.events.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import qr.payment.application.events.port.in.EventHandler;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.infrastructure.persistence.repository.read.payment.PaymentInfoReadRepository;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentEventHandler implements EventHandler {
    private static final String HANDLER_TYPE = "PAYMENT_SAVED";
    private final PaymentInfoReadRepository paymentInfoReadRepository;
    private final ObjectMapper objectMapper;
    private final RedisTemplate<String, Object> lz4RedisTemplate;

    @Override
    public boolean canHandle(String eventType) {
        return HANDLER_TYPE.equals(eventType);
    }

    @Override
    public void handle(String payload) {
        try {
            PaymentInfo paymentInfo = objectMapper.readValue(payload, PaymentInfo.class);
            paymentInfoReadRepository.save(paymentInfo);
            log.info("event '{}' paymentId: {}", HANDLER_TYPE, paymentInfo.getPaymentId());
        } catch (JsonProcessingException e) {
            log.error("Json 파싱 실패 '{}'", HANDLER_TYPE, e);
        }
    }
}
