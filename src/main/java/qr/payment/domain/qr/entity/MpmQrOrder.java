package qr.payment.domain.qr.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.domain.qr.constants.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MPM 가맹점주문내역 정보를 나타내는 도메인 엔티티
 */
@Entity
@Table(name = "mpm_qr_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MpmQrOrder {
    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "member_id", nullable = false)
    private String memberId; //

    @Column(name = "merchant_id", nullable = false)
    private String merchantId;

    @Column(name = "order_name", nullable = false)
    private String orderName;

    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", length = 3)
    private Currency currency;

    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false)
    private OrderStatus orderStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "merchant_qr_type", columnDefinition = "MPM QR 유형(STATIC:00,DYNAMIC:01)")
    private MerchantQrType merchantQrType;

    @Column(name = "is_valid", columnDefinition = "QR 검증 결과")
    private Boolean isValid;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * MPM 가맹점주문내역 객체 생성
     * @param id 주문번호
     * @param memberId 회원 ID
     * @param merchantId 가맹점 ID
     * @param orderName 상품정보
     * @param amount 거격
     * @param orderStatus 주문 상태
     * @param merchantQrType MPM QR 타입
     * @param isValid 검증 결과
     */
    @Builder
    private MpmQrOrder(
            Long orderId,
            String memberId,
            String merchantId,
            String orderName,
            BigDecimal amount,
            Currency currency,
            OrderStatus orderStatus,
            MerchantQrType merchantQrType,
            Boolean isValid
    ) {
        this.orderId = orderId;
        this.memberId = memberId;
        this.merchantId = merchantId;
        this.orderName = orderName;
        this.amount = amount;
        this.currency = currency;
        this.orderStatus = orderStatus;
        this.merchantQrType = merchantQrType;
        this.isValid = isValid;
    }

    /**
     * 주문이 결제 가능한 상태인지 확인하는 비즈니스 로직
     * @return 결제 가능하면 true
     */
    public boolean isPayable() {
        return this.orderStatus == OrderStatus.PENDING;
    }

}
