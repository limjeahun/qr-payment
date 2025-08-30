package qr.payment.domain.qr.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import qr.payment.application.qr.command.ScanQrCommand;
import qr.payment.domain.qr.constants.PaymentType;
import qr.payment.domain.qr.value.QrScanSpec;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * QR 정보 도메인 엔티티
 */
@Entity
@Getter
@Table(name = "qr_information")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QrInformation {

    @Id
    @Column(name = "transaction_id", length = 50, nullable = false, columnDefinition = "VARCHAR(50) COMMENT '거래 ID (기본 키)'")
    private String transactionId;

    @Column(name = "member_id", length = 36, nullable = false, columnDefinition = "VARCHAR(36) COMMENT '회원 고유 ID'")
    private String memberId;

    @Column(name = "scheme", length = 20, nullable = false, columnDefinition = "VARCHAR(20) COMMENT 'cnpc와 같은 스킴'")
    private String scheme;

    @Column(name = "domain", length = 255, nullable = false, columnDefinition = "VARCHAR(255) COMMENT '도메인 주소 (arqr.clr.com)'")
    private String domain;

    @Column(name = "merchant_id", length = 50, nullable = false, columnDefinition = "VARCHAR(50) COMMENT '가맹점 ID'")
    private String merchantId;

    @Column(name = "transaction_type", length = 10, nullable = false, columnDefinition = "VARCHAR(10) COMMENT '거래 유형 (예: DC, CC)'")
    private String transactionType;

    @Column(name = "sequence_number", length = 10, columnDefinition = "VARCHAR(10) COMMENT '거래 순번'")
    private String sequenceNumber;

    @Column(name = "amount", precision = 15, scale = 2, nullable = false, columnDefinition = "DECIMAL(15,2) COMMENT '거래 금액 (숫자 값)'")
    private BigDecimal amount;

    @Column(name = "currency", length = 3, nullable = false, columnDefinition = "CHAR(3) COMMENT '통화 코드 (예: CNY)'")
    private String currency;

    @Column(name = "service_area", length = 10, columnDefinition = "VARCHAR(10) COMMENT '서비스 지역 코드'")
    private String serviceArea;

    @Column(name = "service_id", length = 30, columnDefinition = "VARCHAR(30) COMMENT '서비스 ID'")
    private String serviceId;

    @Column(name = "serial_number", length = 20, columnDefinition = "VARCHAR(20) COMMENT '시리얼 번호'")
    private String serialNumber;

    @Column(name = "security_code", length = 255, columnDefinition = "VARCHAR(255) COMMENT '보안 코드 (해시 또는 암호화된 값)'")
    private String securityCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", columnDefinition = "QR 결제 유형(MPM:0117,CPM:0116)")
    private PaymentType paymentType;

    @Column(name = "created_at", updatable = false, columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '생성 시각'")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정 시각'")
    private LocalDateTime updatedAt;

    public static QrInformation createFromScanQrCommand(String tx1234, String member1, String cnpc, String s, String number, String dc, String number1, int i, String cny, String number2, String number3, String number4, String number5, String s1, PaymentType paymentType) {
        return null;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * QR 코드 데이터를 생성
     * @param spec QR 정보
     * @return QrInformation Entity 객체
     */
    public static QrInformation createFromScanQrSpec(QrScanSpec spec) {
        QrInformation qr = new QrInformation();
        qr.memberId = spec.memberId();
        qr.scheme = spec.scheme();
        qr.domain = spec.domain();
        qr.merchantId = spec.merchantId();
        qr.transactionType = spec.transactionType();
        qr.transactionId = spec.transactionId();
        qr.sequenceNumber = spec.sequenceNumber();
        qr.amount = spec.amountValue();
        qr.currency = spec.currency();
        qr.serviceArea = spec.serviceArea();
        qr.serviceId = spec.serviceId();
        qr.serialNumber = spec.serialNumber();
        qr.securityCode = spec.securityCode();
        qr.paymentType = PaymentType.MPM;
        qr.createdAt = LocalDateTime.now();
        qr.updatedAt = LocalDateTime.now();
        return qr;
    }

}
