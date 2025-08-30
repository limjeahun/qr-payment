package qr.payment.domain.payment.value;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import qr.payment.domain.payment.entity.QrPaymentFees;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 결제 금액 + 환율 + 수수료 적용
 */
@Getter
@Slf4j
public class PaymentCalculation {

    private final BigDecimal originalAmount;
    private final AssetInfo assetInfo;
    private final ExchangeRateInfo exchangeRateInfo;
    private final List<QrPaymentFees> qrPaymentFees;

    private BigDecimal krwAmountBeforeFees;
    private List<FeeResult> feeResults;
    private BigDecimal totalKrwAmount;

    private static final int KRW_SCALE = 0;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private PaymentCalculation(BigDecimal originalAmount, AssetInfo assetInfo, ExchangeRateInfo exchangeRateInfo, List<QrPaymentFees> qrPaymentFees) {
        this.originalAmount = originalAmount;
        this.assetInfo = assetInfo;
        this.exchangeRateInfo = exchangeRateInfo;
        this.qrPaymentFees = qrPaymentFees;
        this.calculate();
    }

    public static PaymentCalculation of(BigDecimal originalAmount, AssetInfo assetInfo, ExchangeRateInfo exchangeRateInfo, List<QrPaymentFees> qrPaymentFees) {
        return new PaymentCalculation(originalAmount, assetInfo, exchangeRateInfo, qrPaymentFees);
    }

    /**
     * 결제 금액 대비 잔액 확인
     * @return boolean
     */
    public boolean isPayable() {
        if (this.totalKrwAmount == null) return false;
        BigDecimal balance = this.assetInfo.balance();
        BigDecimal point = this.assetInfo.point();
        BigDecimal asset = balance.add(point);

        log.info("asset: {}, totalKrwAmount: {}", asset, totalKrwAmount);
        return asset.compareTo(this.totalKrwAmount) >= 0;
    }

    /**
     * 모든 계산 단계를 순차적으로 실행.
     */
    private void calculate() {
        this.convertToKrw();
        this.calculateFees();
        this.sumTotalAmount();
    }

    /**
     * 1. 원본 금액을 원화로 환산
     */
    private void convertToKrw() {
        this.krwAmountBeforeFees = this.originalAmount.multiply(this.exchangeRateInfo.exchangeRate())
                .setScale(KRW_SCALE, ROUNDING_MODE);
        log.info("krwAmountBeforeFees: {}", krwAmountBeforeFees);
    }

    /**
     * 2. 모든 수수료 계산
     */
    private void calculateFees() {
        this.feeResults = qrPaymentFees.stream()
                .map(feePolicy ->
                        new FeeResult(
                                feePolicy.getBankCode(),
                                feePolicy.getFeeType().calculate(this.krwAmountBeforeFees, feePolicy.getFeeValue()),
                                feePolicy.getCurrency()
                        )
                )
                .toList();
    }

    /**
     * 3. 최종 금액 합산 (원금 + 수수료)
     */
    private void sumTotalAmount() {
        BigDecimal totalFees = this.feeResults.stream()
                .map(FeeResult::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalKrwAmount = this.krwAmountBeforeFees.add(totalFees);
        log.info("totalFees: {}", totalFees);
    }

}
