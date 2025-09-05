package qr.payment.domain.payment.document;



import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;
import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Builder(access = AccessLevel.PRIVATE)
@RedisHash("paymentInfo") // Redis의 Key-Value 형식에서 keyspace(일종의 테이블명)를 지정
public class PaymentInfo {
    @Id // 이 필드가 Redis Key의 일부가 됨
    private final String approvalId;
    private final String paymentId;
    private final Long orderId;
    @Indexed
    private final String memberId;
    private final String merchantId;
    private final String orderName;
    private final BigDecimal finalKrwAmount;
    private final BigDecimal amount;
    private final Currency currency;
    private final BigDecimal externalFee;
    private final BigDecimal internalFee;
    private final ApprovalStatus approvalStatus;
    @Indexed
    private final LocalDateTime createdAt;


    public static PaymentInfo create(
            String approvalId,
            String paymentId,
            Long orderId,
            String memberId,
            String merchantId,
            String orderName,
            BigDecimal finalKrwAmount,
            BigDecimal amount,
            Currency currency,
            BigDecimal externalFee,
            BigDecimal internalFee,
            ApprovalStatus approvalStatus
    ){
        return PaymentInfo.builder()
                .approvalId(approvalId)
                .paymentId(paymentId)
                .orderId(orderId)
                .memberId(memberId)
                .merchantId(merchantId)
                .orderName(orderName)
                .finalKrwAmount(finalKrwAmount)
                .amount(amount)
                .currency(currency)
                .externalFee(externalFee)
                .internalFee(internalFee)
                .approvalStatus(approvalStatus)
                .createdAt(LocalDateTime.now())
                .build();
    }


}
