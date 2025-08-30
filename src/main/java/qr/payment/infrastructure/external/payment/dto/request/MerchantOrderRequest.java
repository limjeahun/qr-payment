package qr.payment.infrastructure.external.payment.dto.request;

import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.qr.entity.MpmQrOrder;

import java.math.BigDecimal;

public record MerchantOrderRequest(
    String memberId,
    Long orderId,
    String merchantId,
    Currency currency,
    BigDecimal amount
) {

    public static MerchantOrderRequest from(MpmQrOrder mpmQrOrder){
        return new MerchantOrderRequest(
                mpmQrOrder.getMemberId(),
                mpmQrOrder.getOrderId(),
                mpmQrOrder.getMerchantId(),
                mpmQrOrder.getCurrency(),
                mpmQrOrder.getAmount()
        );
    }

}
