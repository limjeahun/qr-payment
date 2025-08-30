package qr.payment.application.qr.dto;

import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.domain.qr.entity.MpmQrOrder;
import qr.payment.domain.qr.entity.QrInformation;

import java.math.BigDecimal;
import java.util.Map;

/**
 * QR 코드 스캔 및 적재 결과
 * @param memberId 회원 ID
 * @param currency 통화
 * @param orderId 주문번호
 * @param amount  가격
 * @param qrType MPM QR 타입
 * @param isPayable 결제 가능 유무
 * @param merchantId 가맹점 ID
 */
public record QrScanResult(
        String memberId,
        String currency,
        Long orderId,
        BigDecimal amount,
        MerchantQrType qrType,
        boolean isPayable,
        String merchantId
) {

    /**
     * 스캔한 QR 코드 결제 검증 결과 정보
     * @param qr  QR 정보
     * @param order 가맹점주문정보
     * @return QrScanResult
     */
    public static QrScanResult from(QrInformation qr, MpmQrOrder order) {
        return new QrScanResult(
                qr.getMemberId(),
                qr.getCurrency(),
                order.getOrderId(),
                order.getAmount(),
                order.getMerchantQrType(),
                order.isPayable(),
                order.getMerchantId()
        );
    }


}
