package qr.payment.presentation.payment.response;

import io.swagger.v3.oas.annotations.media.Schema;
import qr.payment.application.payment.dto.PaymentInfoResult;
import qr.payment.domain.payment.constants.ApprovalStatus;
import qr.payment.domain.payment.constants.Currency;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PaymentInfoResponse(
        @Schema(description = "승인 ID", type = "String")
        String approvalId,
        @Schema(description = "결제 ID", type = "String")
        String paymentId,
        @Schema(description = "주문 ID", type = "Long")
        Long orderId,
        @Schema(description = "회원 ID", type = "String")
        String memberId,
        @Schema(description = "가맹점 ID", type = "String")
        String merchantId,
        @Schema(description = "상품명", type = "String")
        String orderName,
        @Schema(description = "결제 금액(원)", type = "BigDecimal")
        BigDecimal finalKrwAmount,
        @Schema(description = "결제 금액(해외)", type = "BigDecimal")
        BigDecimal amount,
        @Schema(description = "통화", type = "String")
        Currency currency,
        @Schema(description = "해외 결제 수수료", type = "BigDecimal")
        BigDecimal externalFee,
        @Schema(description = "결제 수수료", type = "BigDecimal")
        BigDecimal internalFee,
        @Schema(description = "승인 상태", type = "String")
        ApprovalStatus approvalStatus,
        @Schema(description = "승인 날짜", type = "LocalDateTime")
        LocalDateTime createdAt
) {
        // List<PaymentInfoResult> paymentInfoResults
        public static List<PaymentInfoResponse> from(List<PaymentInfoResult> paymentInfoResults) {
                return paymentInfoResults.stream()
                        .map(PaymentInfoResponse::from)
                        .toList();
        }

        public static PaymentInfoResponse from(PaymentInfoResult result) {
                return new PaymentInfoResponse(
                        result.approvalId(),
                        result.paymentId(),
                        result.orderId(),
                        result.memberId(),
                        result.merchantId(),
                        result.orderName(),
                        result.finalKrwAmount(),
                        result.amount(),
                        result.currency(),
                        result.externalFee(),
                        result.internalFee(),
                        result.approvalStatus(),
                        result.createdAt()
                );
        }

}
