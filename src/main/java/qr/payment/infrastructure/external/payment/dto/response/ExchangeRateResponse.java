package qr.payment.infrastructure.external.payment.dto.response;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.value.ExchangeRateInfo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public record ExchangeRateResponse(
        String baseCurrency,
        String counterCurrency,
        BigDecimal exchangeRate,
        String baseDateTime
) {

    public ExchangeRateResponse {
        Objects.requireNonNull(baseCurrency, "baseCurrency IS NULL");
        Objects.requireNonNull(counterCurrency, "counterCurrency IS NULL");
        Objects.requireNonNull(exchangeRate, "exchangeRate IS NULL");
        Objects.requireNonNull(baseDateTime, "baseDateTime IS NULL");
    }

    public ExchangeRateInfo toDomain() {
        return new ExchangeRateInfo(
                Currency.fromName(baseCurrency),
                Currency.fromName(counterCurrency),
                exchangeRate,
                OffsetDateTime.parse(this.baseDateTime, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toLocalDateTime()
        );
    }
}
