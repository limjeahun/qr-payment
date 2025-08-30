package qr.payment.domain.payment.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.constants.PaymentStatus;
import qr.payment.domain.payment.value.FeeResult;
import qr.payment.domain.payment.value.PaymentCalculation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MPM 예비거래 Entity
 */
@Entity
@Table(name = "mpm_pre_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@IdClass(MpmPrePaymentId.class)
public class MpmPrePayment {

    @Id
    @Column(name = "payment_id", length = 50)
    private String paymentId;

    @Id
    @Column(name = "member_id", length = 50)
    private String memberId;

    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Id
    @Column(name = "merchant_id", length = 50)
    private String merchantId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3)
    private Currency currency;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "external_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal externalAmount;

    @Column(name = "internal_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal internalAmount;

    @Column(name = "external_fee", nullable = false, precision = 10, scale = 4)
    private BigDecimal externalFee;

    @Column(name = "internal_fee", nullable = false, precision = 10, scale = 4)
    private BigDecimal internalFee;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 예비 거래 정보 생성
     * @param paymentId 결제 ID
     * @param memberId 회원 ID
     * @param orderId 주문 ID
     * @param merchantId 가맹점 ID
     * @param currency 결제 통화
     * @param amount 결제 가격
     * @param paymentStatus 임시 거래 상태
     */
    public MpmPrePayment(String paymentId, String memberId, Long orderId, String merchantId, Currency currency, BigDecimal amount, PaymentStatus paymentStatus) {
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.orderId = orderId;
        this.merchantId = merchantId;
        this.currency = currency;
        this.amount = amount;
        this.paymentStatus = paymentStatus;
    }

    /**
     * 예비거래 결제 정보 Update
     * @param calculation 결제 금액 + 환율 + 수수료 적용 정보
     */
    public void updateFromPaymentCalculation(PaymentCalculation calculation) {
        this.externalAmount = calculation.getFeeResults().stream()
                .filter(fee -> fee.currency() == this.currency)
                .map(FeeResult::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.internalAmount = calculation.getFeeResults().stream()
                .filter(fee -> fee.currency() == Currency.KRW)
                .map(FeeResult::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.externalFee = calculation.getQrPaymentFees().stream()
                .filter(qrPaymentFees -> qrPaymentFees.getCurrency() == this.currency)
                .map(QrPaymentFees::getFeeValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.internalFee = calculation.getQrPaymentFees().stream()
                .filter(qrPaymentFees -> qrPaymentFees.getCurrency() == Currency.KRW)
                .map(QrPaymentFees::getFeeValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 예비거래 결제 가능 확인
     * @return boolean
     */
    public boolean isPayable() {
        return this.paymentStatus == PaymentStatus.REQUESTED;
    }

}
