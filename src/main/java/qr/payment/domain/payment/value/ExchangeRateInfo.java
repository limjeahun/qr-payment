package qr.payment.domain.payment.value;

import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExchangeRateInfo(
        Currency baseCurrency,
        Currency counterCurrency,
        BigDecimal exchangeRate,
        LocalDateTime baseDateTime
) {

}
