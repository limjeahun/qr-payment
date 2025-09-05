package qr.payment.infrastructure.external.payment;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmApprovalPayment;
import qr.payment.domain.payment.entity.MpmPrePayment;
import qr.payment.application.payment.port.out.PaymentApiPort;
import qr.payment.domain.payment.value.AssetInfo;
import qr.payment.domain.payment.value.ExchangeRateInfo;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.infrastructure.external.payment.dto.request.MerchantOrderRequest;
import qr.payment.infrastructure.external.payment.dto.request.PointChargeRequest;
import qr.payment.infrastructure.external.payment.dto.request.PointDeductRequest;
import qr.payment.infrastructure.external.payment.dto.request.TransactionNotificationRequest;
import qr.payment.infrastructure.external.payment.dto.response.*;
import qr.payment.presentation.common.exception.BusinessException;

import java.math.BigDecimal;

/**
 * QrApiPort 의 Feign Client 구현체
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentApiAdapter implements PaymentApiPort {

    private final AssetApiClient assetApiClient;
    private final ExchangeRateApiClient exchangeRateApiClient;
    private final PaymentApiClient paymentApiClient;

    /**
     * 고객 자산정보 조회
     * @param memberId 회원 아이디
     * @return Optional<AssetInfo>
     */
    @Override
    public AssetInfo findAssetInfo(String memberId, Currency currency) {
        AssetInfoResponse response = assetApiClient.findAssetInfo(memberId, currency);
        return response.toDomain();
    }

    /**
     * 환율 정보 조회
     * @param baseCurrency 기준 통화
     * @param counterCurrency 상대 통화
     * @return ExchangeRateInfo
     */
    @Override
    public ExchangeRateInfo loadExchangeRate(Currency baseCurrency, Currency counterCurrency) {
        ExchangeRateResponse response = exchangeRateApiClient.loadExchangeRate(baseCurrency, counterCurrency);
        return response.toDomain();
    }

    /**
     * 가맹점 주문요청
     * @param mpmQrOrder MPM 가맹점주문내역 정보
     * @return MpmPrePayment
     */
    @Override
    public MpmPrePayment requestMerchantOrder(MpmQrOrder mpmQrOrder) {
        MerchantOrderResponse response = paymentApiClient.requestMerchantOrder(MerchantOrderRequest.from(mpmQrOrder));
        if (!response.resultCode().equals("000000")) {
            throw new BusinessException("MPM 예비거래 - 가맹점 주문요청을 실패 했습니다.");
        }
        return response.toDomain();
    }

    /**
     * 포인트 충전
     * @param memberId 회원 ID
     * @param accountNo 게좌 정보
     * @param chargePoint 충전 포인트
     */
    @Override
    public void chargePoint(String memberId, String accountNo, BigDecimal chargePoint) {
        PointChargeResponse response = assetApiClient.chargePoint(PointChargeRequest.of(memberId, accountNo, chargePoint));
        if (!response.success()) {
            throw new BusinessException("포인트 충전에 실패 했습니다.");
        }
    }

    /**
     * 포인트 사용
     * @param memberId 회원 ID
     * @param deductPoint 사용 포인트
     */
    @Override
    public void deductPoint(String memberId, BigDecimal deductPoint) {
        PointDeductResponse response = assetApiClient.deductPoint(PointDeductRequest.of(memberId, deductPoint));
        if (!response.success()) {
            throw new BusinessException("포인트 결제에 실패 했습니다.");
        }
    }

    @Override
    public MpmApprovalPayment notifyTransactionResult(MpmPrePayment mpmPrePayment) {
        TransactionNotificationResponse response = paymentApiClient.notifyTransactionResult(TransactionNotificationRequest.from(mpmPrePayment));
        if (!response.resultCode().equals("000000")) {
            throw new BusinessException("MPM 거래승인요청 - 거래결과통보 요청을 실패 했습니다.");
        }
        return response.toDomain();
    }

}
