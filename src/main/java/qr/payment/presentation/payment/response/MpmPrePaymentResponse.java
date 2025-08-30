package qr.payment.presentation.payment.response;

import io.swagger.v3.oas.annotations.media.Schema;
import qr.payment.application.payment.dto.MpmPrePaymentResult;
import qr.payment.domain.payment.constants.Currency;

public record MpmPrePaymentResponse(
        @Schema(description = "회원식별번호", type = "String")
        String memberId,

        @Schema(description = "결제 ID", type = "String")
        String paymentId,

        @Schema(description = "주문 번호", type = "Long")
        Long orderId,

        @Schema(description = "가맹점 ID", type = "String")
        String merchantId,

        @Schema(description = "통화 코드", type = "String", example = "CNY")
        Currency currency,

        @Schema(description = "결제 가능 유무", type = "boolean")
        boolean isPayable
) {
        public static MpmPrePaymentResponse from(MpmPrePaymentResult result) {
                return new MpmPrePaymentResponse(
                        result.memberId(),
                        result.paymentId(),
                        result.orderId(),
                        result.merchantId(),
                        result.currency(),
                        result.isPayable()
                );
        }
}
