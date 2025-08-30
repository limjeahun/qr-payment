package qr.payment.domain.payment.document;



import lombok.Getter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;
import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@RedisHash("paymentInfo") // Redis의 Key-Value 형식에서 keyspace(일종의 테이블명)를 지정
public class PaymentInfo {
    @Id // 이 필드가 Redis Key의 일부가 됨
    private String approvalId;
    private String paymentId;
    private Long orderId;
    @Indexed
    private String memberId;
    private String merchantId;
    private String orderName;
    private BigDecimal finalKrwAmount;
    private BigDecimal amount;
    private Currency currency;
    private BigDecimal externalFee;
    private BigDecimal internalFee;
    private ApprovalStatus approvalStatus;
    @Indexed
    private LocalDateTime createdAt;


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
        PaymentInfo paymentInfo = new PaymentInfo();
        paymentInfo.approvalId = approvalId;
        paymentInfo.paymentId = paymentId;
        paymentInfo.orderId = orderId;
        paymentInfo.memberId = memberId;
        paymentInfo.merchantId = merchantId;
        paymentInfo.orderName = orderName;
        paymentInfo.finalKrwAmount = finalKrwAmount;
        paymentInfo.amount = amount;
        paymentInfo.currency = currency;
        paymentInfo.externalFee = externalFee;
        paymentInfo.internalFee = internalFee;
        paymentInfo.approvalStatus = approvalStatus;
        paymentInfo.createdAt = LocalDateTime.now();
        return paymentInfo;
    }


}
