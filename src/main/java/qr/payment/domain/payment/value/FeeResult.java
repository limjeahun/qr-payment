package qr.payment.domain.payment.value;

import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;

public record FeeResult(
        String bankCode,
        BigDecimal amount,
        Currency currency
) {
}
