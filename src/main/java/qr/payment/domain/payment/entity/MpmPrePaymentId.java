package qr.payment.domain.payment.entity;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import qr.payment.domain.payment.constants.Currency;

import java.io.Serializable;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class MpmPrePaymentId implements Serializable {
    private String paymentId;
    private String memberId;
    private Long orderId;
    private String merchantId;
    private Currency currency;
}
