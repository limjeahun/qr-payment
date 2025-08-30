package qr.payment.infrastructure.external.payment.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.payment.constants.PaymentStatus;
import qr.payment.domain.payment.entity.MpmPrePayment;

import java.math.BigDecimal;
import java.util.Objects;

public record MerchantOrderResponse(
        @JsonProperty("result_code")
        String resultCode,

        @JsonProperty("result_msg")
        String resultMsg,

        @JsonProperty("order_info")
        OrderInfo orderInfo

) {

    private record OrderInfo(
            @JsonProperty("payment_id")
            String paymentId,

            @JsonProperty("order_id")
            Long orderId,

            @JsonProperty("member_id")
            String memberId,

            @JsonProperty("merchant_id")
            String merchantId,

            @JsonProperty("currency")
            String currency,

            @JsonProperty("amount")
            BigDecimal amount,

            @JsonProperty("order_status")
            String orderStatus
    ) {}

        public MerchantOrderResponse{
            Objects.requireNonNull(orderInfo, "orderInfo IS NULL");
        }

    /**
     * 예비거래 정보 생성
     * @return MpmPrePayment
     */
    public MpmPrePayment toDomain() {
            return new MpmPrePayment(
                    this.orderInfo.paymentId,
                    this.orderInfo.memberId,
                    this.orderInfo.orderId,
                    this.orderInfo.merchantId,
                    Currency.fromName(this.orderInfo.currency),
                    this.orderInfo.amount,
                    PaymentStatus.fromName(this.orderInfo.orderStatus)
            );
        }

}
