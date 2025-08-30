package qr.payment.domain.payment.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.value.FeeResult;
import qr.payment.domain.payment.value.PaymentCalculation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mpm_approval_payment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MpmApprovalPayment {
    @Id
    @Column(name = "approval_id", length = 50)
    private String approvalId;

    @Column(name = "payment_id", nullable = false, length = 50)
    private String paymentId;

    @Column(name = "member_id", nullable = false, length = 50)
    private String memberId;

    @Column(name = "final_krw_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal finalKrwAmount;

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
    @Column(name = "approval_status", nullable = false, length = 20)
    private ApprovalStatus approvalStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     *
     * @param approvalId 승인 ID
     * @param paymentId 결제 ID
     * @param memberId 회원 ID
     * @param currency 통화
     * @param amount 결제 금액
     * @param approvalStatus 승인 상태
     */
    public MpmApprovalPayment(String approvalId, String paymentId, String memberId, Currency currency, BigDecimal amount, ApprovalStatus approvalStatus) {
        this.approvalId = approvalId;
        this.paymentId = paymentId;
        this.memberId = memberId;
        this.currency = currency;
        this.amount = amount;
        this.approvalStatus = approvalStatus;
    }

    /**
     * 거래결과통보 후 거래 승인요청 정보 UPDATE
     * @param calculation
     */
    public void updateFromPaymentCalculation(PaymentCalculation calculation) {
        this.finalKrwAmount = calculation.getTotalKrwAmount();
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

}
