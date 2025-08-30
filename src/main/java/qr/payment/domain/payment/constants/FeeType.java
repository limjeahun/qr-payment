package qr.payment.domain.payment.constants;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BiFunction;

@Getter
@RequiredArgsConstructor
public enum FeeType {
    /** 비율(%) 수수료 */
    RATE("비율", (baseAmount, feeValue) ->
            baseAmount.multiply(feeValue).setScale(0, RoundingMode.HALF_UP)
    ),
    /** 고정 금액 수수료 */
    FIXED("고정", (baseAmount, feeValue) ->
            feeValue.setScale(0, RoundingMode.HALF_UP)
    ),
    /** 혼합 수수료 */
    MIXED("혼합", (baseAmount, feeValue) ->
            baseAmount.multiply(feeValue).setScale(0, RoundingMode.HALF_UP)
    );

    private final String description;
    // BiFunction<기준금액, 수수료값, 계산된 수수료>
    private final BiFunction<BigDecimal, BigDecimal, BigDecimal> expression;

    public BigDecimal calculate(BigDecimal baseAmount, BigDecimal feeValue) {
        return this.expression.apply(baseAmount, feeValue);
    }
}
