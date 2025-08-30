package qr.payment.infrastructure.external.payment;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import qr.payment.infrastructure.external.payment.dto.request.MerchantOrderRequest;
import qr.payment.infrastructure.external.payment.dto.request.TransactionNotificationRequest;
import qr.payment.infrastructure.external.payment.dto.response.MerchantOrderResponse;
import qr.payment.infrastructure.external.payment.dto.response.TransactionNotificationResponse;

@FeignClient(
        name = "paymentApiClient",
        url = "${mock-oon.base-url}"
)
public interface PaymentApiClient {
    /**
     * 가맹점 주문요청
     * @param request 가맹점 주문요청 정보
     * @return MerchantOrderResponse
     */
    @PostMapping("/api/v1/merchant-order")
    MerchantOrderResponse requestMerchantOrder(@RequestBody MerchantOrderRequest request);

    /**
     * 거래결과통보
     * @param request 거래결과통보 요청 정보
     * @return TransactionNotificationResponse
     */
    @PostMapping("/api/v1/kbaas/transaction-notification")
    TransactionNotificationResponse notifyTransactionResult(@RequestBody TransactionNotificationRequest request);
}
