package qr.payment.domain.payment.entity;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.constants.FeeType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "qr_payment_fees")
@EntityListeners(AuditingEntityListener.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QrPaymentFees {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_code", nullable = false, length = 20)
    private String bankCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "fee_type", nullable = false, length = 1)
    private FeeType feeType;

    @Column(name = "fee_value", nullable = false, precision = 10, scale = 4)
    private BigDecimal feeValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 10)
    private Currency currency;

    @Column(name = "apply_from", nullable = false)
    private LocalDate applyFrom;

    @Column(name = "apply_to")
    private LocalDate applyTo;

    @Column(name = "notes")
    private String notes;

}
