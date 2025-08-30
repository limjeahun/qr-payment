package qr.payment.infrastructure.external.payment;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.infrastructure.external.payment.dto.response.ExchangeRateResponse;

@FeignClient(
        name = "exchangeRateApiClient",
        url = "${mock-oon.base-url}"
)
public interface ExchangeRateApiClient {
    @GetMapping("/api/v1/exchange-rate")
    ExchangeRateResponse loadExchangeRate(@RequestParam("base") Currency baseCurrency, @RequestParam("counter") Currency counterCurrency);
}
