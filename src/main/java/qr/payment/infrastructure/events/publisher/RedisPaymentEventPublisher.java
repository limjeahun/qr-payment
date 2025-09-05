package qr.payment.infrastructure.events.publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import qr.payment.application.events.dto.EventWrapper;
import qr.payment.application.payment.port.out.PaymentEventPublisher;
import qr.payment.domain.payment.document.PaymentInfo;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.qr.entity.MpmQrOrder;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisPaymentEventPublisher implements PaymentEventPublisher {
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final ThreadPoolTaskExecutor ioBoundExecutor;

    private static final String PAYMENT_EVENT_CHANNEL = "common-events";
    private static final String PAYMENT_SAVED_EVENT_TYPE = "PAYMENT_SAVED";

    @Override
    public void publish(MpmApprovalPayment payment, MpmPrePayment prePayment, MpmQrOrder mpmQrOrder) {
        // 1. supplyAsync: 비동기 작업을 시작하고 결과를 반환합니다. (전용 스레드 풀에서 실행)
        CompletableFuture.supplyAsync(() -> convertToPaymentInfo(payment, prePayment, mpmQrOrder), ioBoundExecutor)
            // 2. thenApply: 이전 단계의 결과를 받아 다른 값으로 변환
            .thenApply(paymentInfo -> {
                try {
                    String payload = objectMapper.writeValueAsString(paymentInfo);
                    return new EventWrapper(PAYMENT_SAVED_EVENT_TYPE, payload);
                } catch (JsonProcessingException e) {
                    throw new RuntimeException("Failed to serialize", e);
                }
            })
            // 3. thenAcceptAsync: 최종 결과를 받아 소비하고, 반환값 없음. (전용 스레드 풀에서 실행)
            .thenAcceptAsync(eventWrapper -> redisTemplate.convertAndSend(PAYMENT_EVENT_CHANNEL, eventWrapper), ioBoundExecutor)
            // 4. exceptionally: 이전 과정(supply, apply, accept) 중 어디서든 예외가 발생하면 실행
            .exceptionally(ex -> {
                log.error("PaymentEventAsyncHandler 비동기 실패", ex);
                return null;
            });

    }

    private PaymentInfo convertToPaymentInfo(MpmApprovalPayment payment, MpmPrePayment prePayment, MpmQrOrder mpmQrOrder) {
        return PaymentInfo.create(
                payment.getApprovalId(),
                payment.getPaymentId(),
                prePayment.getOrderId(),
                prePayment.getMemberId(),
                prePayment.getMerchantId(),
                mpmQrOrder.getOrderName(),
                payment.getFinalKrwAmount(),
                mpmQrOrder.getAmount(),
                payment.getCurrency(),
                payment.getExternalFee(),
                payment.getInternalFee(),
                payment.getApprovalStatus()
        );
    }

}
