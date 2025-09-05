package qr.payment.application.payment.port.out;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.domain.payment.value.AssetInfo;
import qr.payment.domain.payment.value.ExchangeRateInfo;
import qr.payment.domain.qr.entity.MpmQrOrder;

import java.math.BigDecimal;

/**
 * 외부 Payment 정보 연동을 위한 Port Interface
 */
public interface PaymentApiPort {
    /**
     * 고객 자산정보 조회
     * @param memberId 회원 아이디
     * @return Optional<AssetInfo>
     */
    AssetInfo findAssetInfo(String memberId, Currency currency);

    /**
     * 환율 정보 조회
     * @param baseCurrency 기준 통화
     * @param counterCurrency 상대 통화
     * @return e
     */
    ExchangeRateInfo loadExchangeRate(Currency baseCurrency, Currency counterCurrency);

    /**
     * 가맹점 주문요청
     * @param mpmQrOrder MPM 가맹점주문내역 정보
     * @return MpmPrePayment
     */
    MpmPrePayment requestMerchantOrder(MpmQrOrder mpmQrOrder);

    /**
     * 포인트 자동충전
     * @param memberId 회원 ID
     * @param accountNo 게좌 정보
     * @param chargePoint 충전 포인트
     */
    void chargePoint(String memberId, String accountNo, BigDecimal chargePoint);

    /**
     * 포인트 차감
     * @param memberId 회원 ID
     * @param deductPoint 사용 포인트
     */
    void deductPoint(String memberId, BigDecimal deductPoint);

    /**
     * 거래결과통보
     * @param mpmPrePayment 예비거래 정보
     * @return MpmApprovalPayment
     */
    MpmApprovalPayment notifyTransactionResult(MpmPrePayment mpmPrePayment);
}
