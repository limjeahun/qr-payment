package qr.payment.domain.payment.value;

import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;

public record AssetInfo(
        String memberId,
        String accountNo,
        BigDecimal balance,
        BigDecimal point,
        Currency currency
) {

    /**
     * 결제 금액과 포인트 비교 후 충전 유무를 확인 한다.
     * @param amount 원화 결제 금액
     * @return boolean
     */
    public boolean isPointTopUpRequired(BigDecimal amount) {
        return amount.compareTo(point) >= 0;
    }

    /**
     * 결제 시 필요한 포인트 구하기
     * 포인트가 더 많은 경우 0 리턴
     * @param amount 원화 결제 금액
     * @return BigDecimal
     */
    public BigDecimal needsAutoChargePoint(BigDecimal amount) {
        return isPointTopUpRequired(amount) ? amount.subtract(point) : BigDecimal.ZERO;
    }

}
