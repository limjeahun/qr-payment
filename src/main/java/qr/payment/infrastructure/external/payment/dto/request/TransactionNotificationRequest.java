package qr.payment.infrastructure.external.payment.dto.request;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmPrePayment;

import java.math.BigDecimal;

public record TransactionNotificationRequest(
        String paymentId,
        String memberId,
        BigDecimal amount,
        Currency currency
) {
    /**
     * 거래결과통보 요청 정보 생성
     * @param mpmPrePayment 예비거래 정보
     * @return TransactionNotificationRequest
     */
    public static TransactionNotificationRequest from(MpmPrePayment mpmPrePayment) {
        return new TransactionNotificationRequest(
                mpmPrePayment.getPaymentId(),
                mpmPrePayment.getMemberId(),
                mpmPrePayment.getAmount(),
                mpmPrePayment.getCurrency()
        );
    }

}
