package qr.payment.application.payment.dto;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.entity.MpmPrePayment;

public record MpmPrePaymentResult(
        String memberId,
        String paymentId,
        Long orderId,
        String merchantId,
        Currency currency,
        boolean isPayable
) {
    public static MpmPrePaymentResult from(MpmPrePayment mpmPrePayment){
        return new MpmPrePaymentResult(
                mpmPrePayment.getMemberId(),
                mpmPrePayment.getPaymentId(),
                mpmPrePayment.getOrderId(),
                mpmPrePayment.getMerchantId(),
                mpmPrePayment.getCurrency(),
                mpmPrePayment.isPayable()
        );
    }

}
