package qr.payment.infrastructure.external.qr.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import qr.payment.domain.payment.constants.Currency;
import qr.payment.domain.qr.constants.MerchantQrType;
import qr.payment.domain.qr.constants.OrderStatus;
import qr.payment.domain.qr.entity.MpmQrOrder;

import java.math.BigDecimal;

public record OrderInquiryResponse(
        @JsonProperty("result_code")
        String resultCode,

        @JsonProperty("result_msg")
        String resultMsg,

        @JsonProperty("order_info")
        OrderInfo orderInfo,

        @JsonProperty("qr_validation")
        QrValidation qrValidation
) {

        private record OrderInfo(
                @JsonProperty("order_id")
                Long orderId,

                @JsonProperty("member_id")
                String memberId,

                @JsonProperty("merchant_id")
                String merchantId,

                @JsonProperty("order_name")
                String orderName,

                @JsonProperty("amount")
                BigDecimal amount,

                @JsonProperty("currency")
                String currency,

                @JsonProperty("order_status")
                String orderStatus,

                @JsonProperty("merchant_qr_type")
                String merchantQrType
        ) {}

        private record QrValidation(
                @JsonProperty("is_valid")
                Boolean isValid,

                @JsonProperty("requested_qr")
                String requestedQr
        ) {}

        /**
         * 응답 받은 MPM 가맹점주문내역 객체 생성
         * @return MpmQrOrder
         */
        public MpmQrOrder toDomain() {
                return MpmQrOrder.builder()
                        .orderId(this.orderInfo.orderId)
                        .memberId(this.orderInfo.memberId)
                        .merchantId(this.orderInfo.merchantId)
                        .orderName(this.orderInfo.orderName)
                        .amount(this.orderInfo.amount)
                        .currency(Currency.fromName(this.orderInfo.currency))
                        .orderStatus(OrderStatus.fromCode(this.orderInfo.orderStatus))
                        .merchantQrType(MerchantQrType.fromCode(this.orderInfo.merchantQrType))
                        .isValid(this.qrValidation.isValid)
                        .build();
        }
}
