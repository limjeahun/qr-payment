package qr.payment.infrastructure.external.payment.dto.response;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.value.AssetInfo;

import java.math.BigDecimal;
import java.util.Objects;

public record AssetInfoResponse(
        String memberId,
        String accountNo,
        BigDecimal balance,
        BigDecimal point,
        String currency
) {

    public AssetInfoResponse {
        Objects.requireNonNull(memberId, "memberId IS NULL");
        Objects.requireNonNull(accountNo, "accountNo IS NULL");
        Objects.requireNonNull(balance, "balance IS NULL");
        Objects.requireNonNull(point, "point IS NULL");
        Objects.requireNonNull(currency, "currency IS NULL");
    }

    public AssetInfo toDomain() {
        return new AssetInfo(
               memberId,
               accountNo,
               balance,
               point,
               Currency.fromName(currency)
        );
    }
}
